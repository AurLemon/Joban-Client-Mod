package com.lx862.jcm.mod.client.render;

import com.lx862.jcm.mod.block.entity.PIDSBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/**
 * The Light Rail PIDS enclosure has opposed 22.5-degree side planes. The
 * second display must reverse the tilt instead of reusing the front plane.
 */
public final class RVPidsSilBlockEntityRenderer<T extends PIDSBlockEntity> extends PidsBlockEntityRenderer<T> {
    private static final float X_OFFSET = 0.0F;
    private static final float Y_OFFSET = 0.0F;
    private static final float FRONT_Z_OFFSET = 0.0F;
    private static final float BACK_Z_OFFSET = 0.0F;
    private static final float FRONT_X_TILT_DEGREES = 0.0F;
    private static final float BACK_X_TILT_DEGREES = 0.0F;

    public RVPidsSilBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        super(context, 136, 76, 0.01F, X_OFFSET, Y_OFFSET, FRONT_Z_OFFSET, FRONT_X_TILT_DEGREES);
    }

    @Override
    protected float getZOffset(T blockEntity, boolean backFace) {
        return backFace ? BACK_Z_OFFSET : FRONT_Z_OFFSET;
    }

    @Override
    protected float getXTiltDegrees(T blockEntity, boolean backFace) {
        return backFace ? BACK_X_TILT_DEGREES : FRONT_X_TILT_DEGREES;
    }
}
