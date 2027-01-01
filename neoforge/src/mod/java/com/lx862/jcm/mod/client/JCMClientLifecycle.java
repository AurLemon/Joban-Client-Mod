package com.lx862.jcm.mod.client;

import com.lx862.jcm.mod.client.debug.JcmDebugLog;
import com.lx862.mtrscripting.mod.impl.mtr.MTRContentScripting;
import com.lx862.jcm.mod.scripting.vehicle.VehicleDataCache;
import com.lx862.jcm.mod.scripting.vehicle.VehicleRuntimeBridge;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import org.mtr.block.BlockLiftTrackFloor;
import org.mtr.client.MinecraftClientData;
import org.mtr.MTR;
import org.mtr.core.data.Lift;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongOpenHashSet;

public final class JCMClientLifecycle {
    private static ClientLevel activeLevel;
    private static final LongOpenHashSet SINGLE_INSTRUCTION_LIFTS = new LongOpenHashSet();

    private JCMClientLifecycle() {
    }

    public static void tickClient() {
        var level = isWorldReady() ? Minecraft.getInstance().level : null;
        if (activeLevel != level) {
            if (activeLevel != null) clearClientCaches();
            activeLevel = level;
        }
        if (level == null) return;
        var data = MinecraftClientData.getInstance();
        if (data != null) SINGLE_INSTRUCTION_LIFTS.retainAll(data.liftIdMap.keySet());
        com.lx862.jcm.mod.scripting.pids.PIDSScripts.tick();
        com.lx862.mtrscripting.mod.gui.MTRScriptDebugOverlay.tick();
        VehicleRuntimeBridge.tick();
        com.lx862.mtrscripting.mod.impl.mtr.vehicle.VehicleDataCache.tick();
        MTRContentScripting.tick();
    }

    public static void observeLift(Lift lift, int instructionCount) {
        // Keep only IDs whose last observed count was exactly one (even across refreshed Lift objects).
        if (instructionCount == 1) {
            SINGLE_INSTRUCTION_LIFTS.add(lift.getId());
            return;
        }
        if (!SINGLE_INSTRUCTION_LIFTS.remove(lift.getId()) || instructionCount != 0) return;
        Minecraft client = Minecraft.getInstance();
        ClientLevel level = client.level;
        if (level == null || client.player == null) return;
        BlockPos pos = MTR.positionToBlockPos(lift.getCurrentFloor().getPosition());
        if (level.hasChunkAt(pos) && level.getBlockEntity(pos) instanceof BlockLiftTrackFloor.LiftTrackFloorBlockEntity floor
                && floor.getShouldDing()) {
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                    SoundEvents.NOTE_BLOCK_PLING.value(), SoundSource.BLOCKS, 1, 2, false);
        }
    }

    public static void handleClientDisconnect() {
        if (activeLevel != null) {
            activeLevel = null;
            clearClientCaches();
        }
    }

    private static boolean isWorldReady() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.level != null && minecraft.player != null && minecraft.getConnection() != null;
    }

    public static void clearClientCaches() {
        SINGLE_INSTRUCTION_LIFTS.clear();
        JcmDebugLog.resetRateLimit();
        JcmDebugLog.log("client", "Clearing client caches and runtime state");
        VehicleDataCache.clearData();
        com.lx862.mtrscripting.mod.impl.mtr.vehicle.VehicleDataCache.clearData();
        VehicleRuntimeBridge.clear();
        com.lx862.jcm.mod.scripting.pids.PIDSScripts.clear();
        MTRContentScripting.reset();
        VehicleScriptCatalog.invalidate();
    }
}
