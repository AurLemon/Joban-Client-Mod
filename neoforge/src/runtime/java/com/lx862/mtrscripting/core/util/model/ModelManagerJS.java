package com.lx862.mtrscripting.core.util.model;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import org.mtr.libraries.de.javagl.obj.MtlReader;
import org.mtr.libraries.de.javagl.obj.Obj;
import org.mtr.libraries.de.javagl.obj.ObjFace;
import org.mtr.libraries.de.javagl.obj.ObjReader;
import org.mtr.render.QueuedRenderLayer;

public final class ModelManagerJS {
    private record Key(ResourceLocation id, boolean flipV) {}
    private record Material(ResourceLocation texture, int color) {}
    private static final ResourceLocation WHITE = ResourceLocation.parse("mtr:textures/block/white.png");
    private static final Material DEFAULT = new Material(WHITE, -1);
    private static final Map<Key, Map<String, RawModelJS>> CACHE = new HashMap<>();

    private ModelManagerJS() {}

    public static synchronized void reset() { CACHE.clear(); }
    public static RawModelJS loadRawModel(Object manager, ResourceLocation id, Object atlas) { return loadModel(id, false); }
    public static Map<String, RawModelJS> loadPartedRawModel(Object manager, ResourceLocation id, Object atlas) {
        return loadModelParts(id, false);
    }
    public static ModelJS uploadVertArrays(RawModelJS raw) { return upload(raw); }
    public static ModelJS upload(RawModelJS raw) { return ModelJS.uploadRawModel(raw); }
    public static RawModelJS loadModel(ResourceLocation id) { return loadModel(id, true); }
    public static RawModelJS loadModel(ResourceLocation id, boolean flipV) {
        RawModelJS raw = new RawModelJS();
        loadModelParts(id, flipV).values().forEach(raw::append);
        return raw;
    }
    public static RawModelJS loadModelPart(String name, ResourceLocation id) { return loadModelPart(name, id, true); }
    public static RawModelJS loadModelPart(String name, ResourceLocation id, boolean flipV) {
        return loadModelParts(id, flipV).get(name);
    }

    public static synchronized Map<String, RawModelJS> loadModelParts(ResourceLocation id, boolean flipV) {
        if (!id.getPath().endsWith(".obj")) throw new IllegalArgumentException("Expected an OBJ model: " + id);
        Map<String, RawModelJS> parts = new LinkedHashMap<>();
        CACHE.computeIfAbsent(new Key(id, flipV), ModelManagerJS::read)
                .forEach((name, raw) -> parts.put(name, raw.copy()));
        return parts;
    }

    private static ResourceLocation relative(ResourceLocation base, String path) {
        String normalized = path.replace('\\', '/');
        if (normalized.contains(":")) return ResourceLocation.parse(normalized);
        var file = java.nio.file.Path.of(base.getPath()).resolveSibling(normalized).normalize();
        if (file.isAbsolute() || file.startsWith("..")) throw new IllegalArgumentException("Invalid model path " + path);
        return ResourceLocation.fromNamespaceAndPath(base.getNamespace(), file.toString().replace('\\', '/'));
    }

    private static int channel(float value) { return Math.round(Math.clamp(value, 0F, 1F) * 255); }

    private static Map<String, RawModelJS> read(Key key) {
        var resources = Minecraft.getInstance().getResourceManager();
        Map<String, RawModelJS> parts = new LinkedHashMap<>();
        try (var input = resources.open(key.id)) {
            Obj obj = ObjReader.read(input);
            Map<String, Material> materials = new HashMap<>();
            for (String file : obj.getMtlFileNames()) {
                var library = relative(key.id, file);
                try (var stream = resources.open(library)) {
                    for (var mtl : MtlReader.read(stream)) {
                        var rgb = mtl.getKd();
                        int alpha = mtl.getD() == null ? 255 : channel(mtl.getD());
                        int color = rgb == null ? 0xFFFFFF : channel(rgb.getX()) << 16 | channel(rgb.getY()) << 8 | channel(rgb.getZ());
                        var texture = mtl.getMapKd() == null ? WHITE : relative(library, mtl.getMapKd());
                        materials.put(mtl.getName(), new Material(texture, alpha << 24 | color));
                    }
                }
            }
            Material material = DEFAULT;
            String part = "default";
            for (int i = 0; i < obj.getNumFaces(); i++) {
                ObjFace face = obj.getFace(i);
                String name = obj.getActivatedMaterialGroupName(face);
                if (name != null) material = materials.getOrDefault(name, DEFAULT);
                var groups = obj.getActivatedGroupNames(face);
                if (groups != null && !groups.isEmpty()) part = groups.iterator().next();
                RawModelJS model = parts.computeIfAbsent(part, ignored -> new RawModelJS());
                var vertices = new ArrayList<RawModelJS.Vertex>();
                for (int j = 0; j < face.getNumVertices(); j++) {
                    var p = obj.getVertex(face.getVertexIndex(j));
                    var n = face.containsNormalIndices() ? obj.getNormal(face.getNormalIndex(j)) : null;
                    var uv = face.containsTexCoordIndices() ? obj.getTexCoord(face.getTexCoordIndex(j)) : null;
                    float v = uv == null || uv.getDimensions() < 2 ? 0 : uv.getY();
                    vertices.add(new RawModelJS.Vertex(p.getX(), -p.getY(), -p.getZ(),
                            n == null ? 0 : n.getX(), n == null ? 0 : -n.getY(), n == null ? 0 : -n.getZ(),
                            uv == null ? 0 : uv.getX(), key.flipV ? 1 - v : v, material.color));
                }
                var layer = (material.color >>> 24) == 255 ? QueuedRenderLayer.EXTERIOR : QueuedRenderLayer.EXTERIOR_TRANSLUCENT;
                model.faces.add(new RawModelJS.Face(material.texture, layer, vertices).normals(false));
            }
            return parts;
        } catch (IOException error) {
            throw new UncheckedIOException("Cannot load model " + key.id, error);
        }
    }
}
