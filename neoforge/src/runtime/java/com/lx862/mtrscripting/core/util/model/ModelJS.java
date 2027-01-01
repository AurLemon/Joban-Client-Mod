package com.lx862.mtrscripting.core.util.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.mtr.data.IGui;
import org.mtr.render.MainRenderer;
import org.mtr.render.QueuedRenderLayer;
import org.mtr.render.StoredMatrixTransformations;

/** Immutable batches consumed by MTR's render queue. Material edits replace the batch list. */
public final class ModelJS implements AutoCloseable {
    private record Material(ResourceLocation texture, QueuedRenderLayer layer) {}
    private record Batch(Material material, List<RawModelJS.Vertex> vertices) {}
    private volatile List<Batch> batches;

    private ModelJS(List<Batch> batches) { this.batches = batches; }

    public static ModelJS uploadRawModel(RawModelJS raw) {
        Map<Material, List<RawModelJS.Vertex>> groups = new LinkedHashMap<>();
        for (var face : raw.faces) {
            var material = new Material(face.texture(), face.layer());
            var out = groups.computeIfAbsent(material, key -> new ArrayList<>());
            var vertices = face.vertices();
            if (vertices.size() == 4) {
                out.addAll(vertices);
            } else {
                // Minecraft's entity layers consume quads. Repeat the final vertex of each triangle.
                for (int i = 2; i < vertices.size(); i++) {
                    out.add(vertices.getFirst());
                    out.add(vertices.get(i - 1));
                    out.add(vertices.get(i));
                    out.add(vertices.get(i));
                }
            }
        }
        return new ModelJS(groups.entrySet().stream().map(e -> new Batch(e.getKey(), List.copyOf(e.getValue()))).toList());
    }

    public ModelJS copyForMaterialChanges() { return new ModelJS(batches); }

    public synchronized void replaceTexture(String oldTexture, ResourceLocation texture) {
        batches = batches.stream().map(batch -> {
            String path = batch.material.texture.getPath();
            return oldTexture == null || oldTexture.equals(path.substring(path.lastIndexOf('/') + 1))
                    ? new Batch(new Material(texture, batch.material.layer), batch.vertices) : batch;
        }).toList();
    }

    public void replaceAllTexture(ResourceLocation texture) { replaceTexture(null, texture); }

    public void draw(StoredMatrixTransformations transform, int light) {
        for (Batch batch : batches) {
            var layer = batch.material.layer;
            int packed = switch (layer) {
                case LIGHT, LIGHT_2, LIGHT_TRANSLUCENT -> LightTexture.FULL_BRIGHT;
                case INTERIOR, INTERIOR_TRANSLUCENT -> IGui.MAX_LIGHT_INTERIOR;
                default -> light;
            };
            MainRenderer.scheduleRender(batch.material.texture, false, layer, (stack, consumer, offset) -> {
                transform.transform(stack, offset);
                try {
                    var pose = stack.last();
                    for (var v : batch.vertices) {
                        consumer.addVertex(pose, v.x(), v.y(), v.z()).setColor(v.color()).setUv(v.u(), v.v())
                                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(packed).setNormal(pose, v.nx(), v.ny(), v.nz());
                    }
                } finally {
                    stack.popPose();
                }
            });
        }
    }

    @Override
    public synchronized void close() { batches = List.of(); }
}
