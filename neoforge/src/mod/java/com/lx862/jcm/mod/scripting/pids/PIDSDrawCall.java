package com.lx862.jcm.mod.scripting.pids;

import com.lx862.mtrscripting.core.api.ScriptResultCall;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import org.joml.Matrix4f;

public abstract class PIDSDrawCall<T extends PIDSDrawCall<T>> implements ScriptResultCall {
    public double x, y, w, h;
    public int zOrderOverride = -1;

    PIDSDrawCall(double w, double h) {
        this.w = w;
        this.h = h;
    }

    abstract T self();
    public T pos(double x, double y) { this.x = x; this.y = y; return self(); }
    public T size(double w, double h) { this.w = w; this.h = h; return self(); }
    public T zOrder(int order) {
        if (order < 0) throw new IllegalArgumentException("Z-Order must be 0 or above.");
        zOrderOverride = order;
        return self();
    }
    public void draw(PIDSScriptContext context) { context.draw(this); }

    private org.mtr.render.StoredMatrixTransformations transform;

    public T matrices(com.lx862.mtrscripting.core.util.Matrices matrices) {
        transform = matrices == null ? null : matrices.compileStoredMatrixTransformations();
        return self();
    }

    Command capture(float depth) {
        Command command = snapshot(depth);
        if (transform == null) return command;
        var stack = new com.mojang.blaze3d.vertex.PoseStack();
        transform.transform(stack, net.minecraft.world.phys.Vec3.ZERO);
        Matrix4f adjustment = new Matrix4f().scaling(96, -96, -96).mul(stack.last().pose())
                .scale(1F / 96, -1F / 96, -1F / 96);
        stack.popPose();
        return (font, matrix, buffers, light) -> command.render(font, new Matrix4f(matrix).mul(adjustment), buffers, light);
    }

    abstract Command snapshot(float depth);

    interface Command {
        void render(Font font, Matrix4f matrix, MultiBufferSource buffers, int light);
    }
}
