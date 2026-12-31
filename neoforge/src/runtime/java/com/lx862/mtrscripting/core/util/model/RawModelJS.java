package com.lx862.mtrscripting.core.util.model;

import com.lx862.mtrscripting.core.util.ScriptVector3f;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.UnaryOperator;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.mtr.render.QueuedRenderLayer;

public final class RawModelJS {
    record Vertex(float x, float y, float z, float nx, float ny, float nz, float u, float v, int color) {
        Vector3f position() { return new Vector3f(x, y, z); }
        Vertex transformed(Vector3f p, Vector3f n) {
            if (n.lengthSquared() > 0) n.normalize();
            return new Vertex(p.x, p.y, p.z, n.x, n.y, n.z, u, v, color);
        }
    }

    record Face(ResourceLocation texture, QueuedRenderLayer layer, List<Vertex> vertices) {
        Face {
            vertices = List.copyOf(vertices);
            if (vertices.size() < 3) throw new IllegalArgumentException("A face needs at least three vertices");
        }
        Face map(UnaryOperator<Vertex> operation) {
            return new Face(texture, layer, vertices.stream().map(operation).toList());
        }
        Face normals(boolean force) {
            var a = vertices.getFirst().position();
            var normal = vertices.get(1).position().sub(a).cross(vertices.get(2).position().sub(a));
            return map(v -> force || (v.nx == 0 && v.ny == 0 && v.nz == 0)
                    ? v.transformed(v.position(), new Vector3f(normal)) : v);
        }
    }

    final List<Face> faces = new ArrayList<>();
    public String renderType;
    public RawModelJS() {}
    public RawModelJS(RawModelJS model) { append(model); }
    public void append(RawModelJS other) { faces.addAll(other.faces); }
    public RawModelJS copy() {
        RawModelJS result = new RawModelJS(this);
        result.renderType = renderType;
        return result;
    }
    public RawModelJS copyForMaterialChanges() { return copy(); }

    private void transform(Matrix4f matrix, Matrix4f normals, boolean reverse) {
        faces.replaceAll(face -> {
            Face mapped = face.map(v -> v.transformed(matrix.transformPosition(v.position()),
                    normals.transformDirection(new Vector3f(v.nx, v.ny, v.nz))));
            return reverse ? new Face(mapped.texture, mapped.layer, mapped.vertices.reversed()) : mapped;
        });
    }

    public void applyTranslation(float x, float y, float z) {
        transform(new Matrix4f().translation(x, -y, -z), new Matrix4f(), false);
    }

    public void applyRotation(ScriptVector3f axis, float angle) {
        var vector = new Vector3f(axis.x(), axis.y(), axis.z());
        if (vector.lengthSquared() == 0) throw new IllegalArgumentException("Empty rotation axis");
        var rotation = new Matrix4f().rotation(angle, vector.normalize());
        transform(rotation, rotation, false);
    }

    public void applyScale(float x, float y, float z) {
        transform(new Matrix4f().scaling(x, y, z), new Matrix4f().scaling(
                x == 0 ? 0 : 1 / x, y == 0 ? 0 : 1 / y, z == 0 ? 0 : 1 / z), x * y * z < 0);
    }

    public void applyMirror(boolean x, boolean y, boolean z) { applyMirror(x, y, z, x, y, z); }

    public void applyMirror(boolean x, boolean y, boolean z, boolean nx, boolean ny, boolean nz) {
        transform(new Matrix4f().scaling(x ? -1 : 1, y ? -1 : 1, z ? -1 : 1),
                new Matrix4f().scaling(nx ? -1 : 1, ny ? -1 : 1, nz ? -1 : 1), x ^ y ^ z);
    }

    public void applyUVMirror(boolean u, boolean v) {
        faces.replaceAll(face -> face.map(p -> new Vertex(p.x, p.y, p.z, p.nx, p.ny, p.nz,
                u ? 1 - p.u : p.u, v ? 1 - p.v : p.v, p.color)));
    }

    public void generateNormals() { faces.replaceAll(face -> face.normals(true)); }

    public void triangulate() {
        List<Face> source = List.copyOf(faces);
        faces.clear();
        for (Face face : source) {
            var vertices = face.vertices;
            for (int i = 2; i < vertices.size(); i++) {
                faces.add(new Face(face.texture, face.layer, List.of(vertices.getFirst(), vertices.get(i - 1), vertices.get(i))));
            }
        }
    }

    public void distinct() {
        var vertices = new java.util.HashMap<Vertex, Vertex>();
        faces.replaceAll(face -> face.map(v -> vertices.computeIfAbsent(v, ignored -> v)));
    }

    public void replaceTexture(String oldTexture, ResourceLocation texture) {
        faces.replaceAll(face -> {
            String path = face.texture.getPath();
            return path.substring(path.lastIndexOf('/') + 1).equals(oldTexture)
                    ? new Face(texture, face.layer, face.vertices) : face;
        });
    }

    public void replaceAllTexture(ResourceLocation texture) {
        faces.replaceAll(face -> new Face(texture, face.layer, face.vertices));
    }

    public void setAllRenderType(String name) {
        QueuedRenderLayer layer = layer(name);
        faces.replaceAll(face -> new Face(face.texture, layer, face.vertices));
        renderType = name;
    }

    static QueuedRenderLayer layer(String name) {
        return switch (name.toLowerCase(Locale.ROOT).replace("_", "")) {
            case "light", "always on light", "alwaysonlight" -> QueuedRenderLayer.LIGHT;
            case "lighttranslucent" -> QueuedRenderLayer.LIGHT_TRANSLUCENT;
            case "exteriortranslucent" -> QueuedRenderLayer.EXTERIOR_TRANSLUCENT;
            case "interiortranslucent" -> QueuedRenderLayer.INTERIOR_TRANSLUCENT;
            default -> QueuedRenderLayer.valueOf(name.toUpperCase(Locale.ROOT));
        };
    }
}
