package com.lx862.jcm.mod.client.render;

import com.lx862.jcm.mod.block.entity.SignalLightInvertedBlockEntity;
import com.lx862.jcm.mod.config.JCMClientConfig;
import net.minecraft.client.multiplayer.ClientLevel;
import org.mtr.render.RenderSignalLight2Aspect;
import org.mtr.render.StoredMatrixTransformations;

public final class SignalLightInvertedBlockEntityRenderer extends RenderSignalLight2Aspect<SignalLightInvertedBlockEntity> {
    public SignalLightInvertedBlockEntityRenderer(int proceedColor, boolean redOnTop) {
        // Inverting the colour must leave the occupied lamp at the original height.
        super(!redOnTop, proceedColor);
    }

    @Override
    protected void render(StoredMatrixTransformations transforms, SignalLightInvertedBlockEntity entity, ClientLevel level,
                          float tickDelta, int packedLight, int occupiedAspect, boolean backSide) {
        if (JCMClientConfig.INSTANCE.disableRendering.value()) return;
        super.render(transforms, entity, level, tickDelta, packedLight, occupiedAspect > 0 ? 0 : 1, backSide);
    }
}
