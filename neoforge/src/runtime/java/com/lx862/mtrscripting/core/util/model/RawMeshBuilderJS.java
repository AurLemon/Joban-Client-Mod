package com.lx862.mtrscripting.core.util.model;

import com.lx862.mtrscripting.core.util.ScriptVector3f;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import org.mtr.render.QueuedRenderLayer;

public final class RawMeshBuilderJS {
    private final RawModelJS model = new RawModelJS();
    private final List<RawModelJS.Vertex> vertices = new ArrayList<>();
    private final int faceSize;
    private final ResourceLocation texture;
    private final QueuedRenderLayer layer;
    private float x, y, z, nx, ny, nz, u, v;
    private int color = -1;

    public RawMeshBuilderJS(int faceSize, String renderType, ResourceLocation texture) {
        if (faceSize < 3) throw new IllegalArgumentException("Invalid face size");
        this.faceSize = faceSize;
        this.texture = texture;
        layer = RawModelJS.layer(renderType);
    }

    public RawModelJS getMesh() { return model; }
    public RawModelJS asRawModel() { return model.copy(); }

    public RawMeshBuilderJS reset() {
        model.faces.clear();
        vertices.clear();
        color = -1;
        x = y = z = nx = ny = nz = u = v = 0;
        return this;
    }

    public RawMeshBuilderJS vertex(ScriptVector3f p) { return vertex(p.x(), p.y(), p.z()); }
    public RawMeshBuilderJS vertex(double x, double y, double z) {
        this.x = (float) x;
        this.y = (float) -y;
        this.z = (float) -z;
        return this;
    }
    public RawMeshBuilderJS normal(float x, float y, float z) {
        nx = x;
        ny = -y;
        nz = -z;
        return this;
    }
    public RawMeshBuilderJS color(int r, int g, int b, int a) {
        color = a << 24 | (r & 255) << 16 | (g & 255) << 8 | b & 255;
        return this;
    }
    public RawMeshBuilderJS uv(float u, float v) {
        this.u = u;
        this.v = v;
        return this;
    }
    public RawMeshBuilderJS endVertex() {
        vertices.add(new RawModelJS.Vertex(x, y, z, nx, ny, nz, u, v, color));
        x = y = z = nx = ny = nz = u = v = 0;
        if (vertices.size() == faceSize) {
            model.faces.add(new RawModelJS.Face(texture, layer, vertices).normals(false));
            vertices.clear();
        }
        return this;
    }
}
