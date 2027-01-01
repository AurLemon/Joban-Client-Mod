package com.lx862.mtrscripting.core.util.render;

import com.lx862.mtrscripting.core.util.ScriptVector3f;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.level.Level;
import org.mtr.data.IGui;
import org.mtr.render.MainRenderer;
import org.mtr.render.MoreRenderLayers;
import org.mtr.render.QueuedRenderLayer;
import org.mtr.render.StoredMatrixTransformations;

public class QuadDrawCall extends RenderDrawCall<QuadDrawCall> {
    private static final int ARGB_BLACK = 0xFF000000;
    private static final ResourceLocation WHITE_TEXTURE = ResourceLocation.fromNamespaceAndPath("mtr", "textures/block/white.png");
    private final QuadDefinition quadDefinition;
    private Direction normalOverride = null;
    private ResourceLocation textureId;
    private QueuedRenderLayer renderType;
    private int color = 0xFFFFFF;
    private float u1 = 0;
    private float v1 = 0;
    private float u2 = 1;
    private float v2 = 1;

    public QuadDrawCall() {
        this.textureId = WHITE_TEXTURE;
        this.quadDefinition = new QuadDefinition();
        this.renderType = QueuedRenderLayer.LIGHT;
    }

    public static QuadDrawCall create() {
        return new QuadDrawCall();
    }

    public static QuadDrawCall create(String comment) {
        return create();
    }

    public QuadDrawCall quad(ScriptVector3f pos1, ScriptVector3f pos2, ScriptVector3f pos3, ScriptVector3f pos4) {
        corner1(pos1);
        corner2(pos2);
        corner3(pos3);
        corner4(pos4);
        return this;
    }

    public QuadDrawCall corner1(ScriptVector3f pos) {
        this.quadDefinition.setPair1(pos);
        return this;
    }

    public QuadDrawCall corner2(ScriptVector3f pos) {
        this.quadDefinition.setPair2(pos);
        return this;
    }

    public QuadDrawCall corner3(ScriptVector3f pos) {
        this.quadDefinition.setPair3(pos);
        return this;
    }

    public QuadDrawCall corner4(ScriptVector3f pos) {
        this.quadDefinition.setPair4(pos);
        return this;
    }

    public QuadDrawCall uv(float u1, float v1, float u2, float v2) {
        this.u1 = u1;
        this.v1 = v1;
        this.u2 = u2;
        this.v2 = v2;
        return this;
    }

    public QuadDrawCall uv(float u2, float v2) {
        this.u1 = 0;
        this.v1 = 0;
        this.u2 = u2;
        this.v2 = v2;
        return this;
    }

    public QuadDrawCall texture(String id) {
        return texture(ResourceLocation.parse(id));
    }

    public QuadDrawCall texture(ResourceLocation id) {
        this.textureId = id;
        return this;
    }

    public QuadDrawCall color(int color) {
        this.color = color;
        return this;
    }

    public QuadDrawCall normal(int x, int y, int z) {
        this.normalOverride = Direction.fromDelta(x, y, z);
        return this;
    }

    public QuadDrawCall renderType(String renderType) {
        this.renderType = QueuedRenderLayer.valueOf(renderType);
        return this;
    }

    public QuadDrawCall copy() {
        QuadDrawCall copy = new QuadDrawCall()
                .texture(this.textureId)
                .corner1(new ScriptVector3f(this.quadDefinition.x1, this.quadDefinition.y1, this.quadDefinition.z1))
                .corner2(new ScriptVector3f(this.quadDefinition.x2, this.quadDefinition.y2, this.quadDefinition.z2))
                .corner3(new ScriptVector3f(this.quadDefinition.x3, this.quadDefinition.y3, this.quadDefinition.z3))
                .corner4(new ScriptVector3f(this.quadDefinition.x4, this.quadDefinition.y4, this.quadDefinition.z4))
                .color(this.color)
                .uv(this.u1, this.v1, this.u2, this.v2)
                .renderType(this.renderType.toString())
                .setMatrices(storedMatrixTransformations);
        copy.normalOverride = this.normalOverride;
        return copy;
    }

    @Override
    public void run(Level world, StoredMatrixTransformations storedMatrixTransformations, Direction facing, int light) {
        super.run(world, storedMatrixTransformations, facing, light);

        MainRenderer.scheduleRender(textureId, false, renderType, (poseStack, vertexConsumer, offset) -> {
            storedMatrixTransformations.transform(poseStack, offset);
            try {
                poseStack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-180));

                boolean renderTypeIsInterior = this.renderType == QueuedRenderLayer.INTERIOR || this.renderType == QueuedRenderLayer.INTERIOR_TRANSLUCENT;
                int finalLight = renderTypeIsInterior ? IGui.MAX_LIGHT_INTERIOR : light;
                Direction normalDirection = this.normalOverride != null ? this.normalOverride : facing;
                emitQuad(poseStack, vertexConsumer, normalDirection, finalLight);
            } finally {
                poseStack.popPose();
            }
        });
    }

    private void emitQuad(PoseStack poseStack, VertexConsumer vertexConsumer, Direction normalDirection, int light) {
        int red = FastColor.ARGB32.red(ARGB_BLACK + this.color);
        int green = FastColor.ARGB32.green(ARGB_BLACK + this.color);
        int blue = FastColor.ARGB32.blue(ARGB_BLACK + this.color);
        int alpha = FastColor.ARGB32.alpha(ARGB_BLACK + this.color);

        addVertex(poseStack, vertexConsumer, quadDefinition.x2, quadDefinition.y2, quadDefinition.z2, u1, v1, red, green, blue, alpha, light, normalDirection);
        addVertex(poseStack, vertexConsumer, quadDefinition.x3, quadDefinition.y3, quadDefinition.z3, u2, v1, red, green, blue, alpha, light, normalDirection);
        addVertex(poseStack, vertexConsumer, quadDefinition.x4, quadDefinition.y4, quadDefinition.z4, u2, v2, red, green, blue, alpha, light, normalDirection);
        addVertex(poseStack, vertexConsumer, quadDefinition.x1, quadDefinition.y1, quadDefinition.z1, u1, v2, red, green, blue, alpha, light, normalDirection);
    }

    private static void addVertex(PoseStack poseStack, VertexConsumer vertexConsumer, float x, float y, float z, float u, float v, int red, int green, int blue, int alpha, int light, Direction normalDirection) {
        PoseStack.Pose pose = poseStack.last();
        vertexConsumer.addVertex(pose, x, y, z)
                .setColor(red, green, blue, alpha)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(pose, normalDirection.getStepX(), normalDirection.getStepY(), normalDirection.getStepZ());
    }

    private RenderType getRenderType(ResourceLocation textureId) {
        if(this.renderType == QueuedRenderLayer.EXTERIOR) {
            return MoreRenderLayers.getExterior(textureId);
        } else if(this.renderType == QueuedRenderLayer.EXTERIOR_TRANSLUCENT) {
            return MoreRenderLayers.getExteriorTranslucent(textureId);
        } else if(this.renderType == QueuedRenderLayer.INTERIOR) {
            return MoreRenderLayers.getInterior(textureId);
        } else if(this.renderType == QueuedRenderLayer.INTERIOR_TRANSLUCENT) {
            return MoreRenderLayers.getInteriorTranslucent(textureId);
        } else if(this.renderType == QueuedRenderLayer.LIGHT) {
            return MoreRenderLayers.getLight(textureId, false);
        } else if(this.renderType == QueuedRenderLayer.LIGHT_TRANSLUCENT) {
            return MoreRenderLayers.getLight(textureId, true);
        } else if(this.renderType == QueuedRenderLayer.LIGHT_2) {
            return MoreRenderLayers.getLight2(textureId);
        }
        throw new IllegalStateException("Unknown render type: " + this.renderType);
    }

    @Override
    public void validate() {
        if(!this.quadDefinition.isValid()) {
            throw new IllegalStateException("Quad definition must have the position of the 4 vertices specified!");
        }
    }

    public static class QuadDefinition {
        private float x1;
        private float y1;
        private float z1;

        private float x2;
        private float y2;
        private float z2;

        private float x3;
        private float y3;
        private float z3;

        private float x4;
        private float y4;
        private float z4;

        private boolean pair1Initialized;
        private boolean pair2Initialized;
        private boolean pair3Initialized;
        private boolean pair4Initialized;

        public QuadDefinition() {
        }

        public void setPair1(ScriptVector3f pos) {
            this.x1 = pos.x();
            this.y1 = pos.y();
            this.z1 = pos.z();
            pair1Initialized = true;
        }

        public void setPair2(ScriptVector3f pos) {
            this.x2 = pos.x();
            this.y2 = pos.y();
            this.z2 = pos.z();
            pair2Initialized = true;
        }

        public void setPair3(ScriptVector3f pos) {
            this.x3 = pos.x();
            this.y3 = pos.y();
            this.z3 = pos.z();
            pair3Initialized = true;
        }

        public void setPair4(ScriptVector3f pos) {
            this.x4 = pos.x();
            this.y4 = pos.y();
            this.z4 = pos.z();
            pair4Initialized = true;
        }

        public boolean isValid() {
            return pair1Initialized && pair2Initialized && pair3Initialized && pair4Initialized;
        }
    }
}
