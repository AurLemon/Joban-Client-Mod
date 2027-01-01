package com.lx862.jcm.mod.client.render;

import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.mtr.core.data.Rail;
import org.mtr.core.data.TransportMode;
import org.mtr.libraries.com.logisticscraft.occlusionculling.DataProvider;
import org.mtr.libraries.com.logisticscraft.occlusionculling.OcclusionCullingInstance;
import org.mtr.libraries.com.logisticscraft.occlusionculling.util.Vec3d;
import org.mtr.render.RenderRails;

/** Opt-in, render-thread-only occlusion for the default rail. Never alters shared rail geometry. */
public final class RailOcclusion implements DataProvider {
    private static final int REACH = 64;
    private static final int PADDING = 2;
    private static final int FRAME_BUDGET = 32768;
    private static final RailOcclusion INSTANCE = new RailOcclusion();

    private final OcclusionCullingInstance culler = new OcclusionCullingInstance(REACH, this);
    private final BlockPos.MutableBlockPos sample = new BlockPos.MutableBlockPos();
    private int remaining;

    private RailOcclusion() {
    }

    public static Consumer<Rail> filter(Consumer<Rail> draw) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null || minecraft.player.isSpectator()
                || RenderRails.isHoldingRailRelated(minecraft.player)) return draw;

        Vec3 camera = minecraft.gameRenderer.getMainCamera().getPosition();
        Vec3d eye = new Vec3d(camera.x, camera.y, camera.z);
        double limit = Math.min(REACH - 2, minecraft.levelRenderer.getLastViewDistance() * 16 + 1);
        INSTANCE.remaining = FRAME_BUDGET;
        INSTANCE.culler.resetCache();
        return rail -> {
            if (INSTANCE.visible(rail, camera, eye, limit)) draw.accept(rail);
        };
    }

    private boolean visible(Rail rail, Vec3 camera, Vec3d eye, double limit) {
        if (remaining <= 0 || rail.getTransportMode() != TransportMode.TRAIN) return true;
        var box = rail.railMath;
        double x0 = box.minX - (double) PADDING, y0 = box.minY - (double) PADDING, z0 = box.minZ - (double) PADDING;
        double x1 = box.maxX + (double) PADDING, y1 = box.maxY + (double) PADDING, z1 = box.maxZ + (double) PADDING;
        // Testing a truncated bound can incorrectly hide the untested end of a long curve.
        if (x0 < camera.x - limit || x1 > camera.x + limit || z0 < camera.z - limit || z1 > camera.z + limit
                || y0 < camera.y - limit || y1 > camera.y + limit || x1 < x0 || y1 < y0 || z1 < z0) return true;
        double cells = (x1 - x0 + 2) * (y1 - y0 + 2) * (z1 - z0 + 2);
        if (cells > remaining) return true;
        // A custom resource can extend arbitrarily far outside the rail's centerline bounds.
        var styles = rail.getStyles();
        if (styles.size() != 1 || !"default".equals(styles.get(0))) return true;
        remaining -= (int) cells;
        return culler.isAABBVisible(new Vec3d(x0, y0, z0), new Vec3d(x1, y1, z1), eye);
    }

    @Override
    public boolean prepareChunk(int chunkX, int chunkZ) {
        // Unknown cells must be treated as transparent, not as a blocked ray.
        return true;
    }

    @Override
    public boolean isOpaqueFullCube(int x, int y, int z) {
        var level = Minecraft.getInstance().level;
        sample.set(x, y, z);
        if (level == null || !level.hasChunkAt(sample)) return false;
        var state = level.getBlockState(sample);
        return state.isSolidRender(level, sample) && state.isCollisionShapeFullBlock(level, sample);
    }
}
