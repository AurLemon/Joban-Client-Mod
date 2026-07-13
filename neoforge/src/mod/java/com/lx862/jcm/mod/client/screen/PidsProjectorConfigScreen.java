package com.lx862.jcm.mod.client.screen;

import com.lx862.jcm.mod.networking.NeoForgeNetworking;
import com.lx862.jcm.mod.networking.payload.PidsProjectorSavePayload;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongAVLTreeSet;

public final class PidsProjectorConfigScreen extends PidsConfigScreen {
    private final double offsetX;
    private final double offsetY;
    private final double offsetZ;
    private final double rotateX;
    private final double rotateY;
    private final double rotateZ;
    private final double scale;

    public PidsProjectorConfigScreen(
            Component title,
            BlockPos blockPos,
            String pidsType,
            String[] customMessages,
            boolean[] rowHidden,
            boolean hidePlatformNumber,
            String presetId,
            long[] platformIds,
            double offsetX,
            double offsetY,
            double offsetZ,
            double rotateX,
            double rotateY,
            double rotateZ,
            double scale) {
        super(title, blockPos, pidsType, customMessages, rowHidden, hidePlatformNumber, presetId, platformIds);
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        this.offsetZ = offsetZ;
        this.rotateX = rotateX;
        this.rotateY = rotateY;
        this.rotateZ = rotateZ;
        this.scale = scale;
    }

    @Override
    protected boolean hasProjectorControls() {
        return true;
    }

    @Override
    protected ProjectorState initialProjectorState() {
        return new ProjectorState(offsetX, offsetY, offsetZ, rotateX, rotateY, rotateZ, scale);
    }

    @Override
    protected void sendSavePayload(
            BlockPos blockPos,
            String[] updatedMessages,
            boolean[] updatedRowHidden,
            boolean hidePlatformNumber,
            String presetId,
            LongAVLTreeSet platformIds,
            ProjectorState projectorState) {
        NeoForgeNetworking.sendToServer(new PidsProjectorSavePayload(
                blockPos,
                updatedMessages,
                updatedRowHidden,
                hidePlatformNumber,
                presetId,
                platformIds.toLongArray(),
                projectorState.offsetX(),
                projectorState.offsetY(),
                projectorState.offsetZ(),
                projectorState.rotateX(),
                projectorState.rotateY(),
                projectorState.rotateZ(),
                projectorState.scale()));
    }
}
