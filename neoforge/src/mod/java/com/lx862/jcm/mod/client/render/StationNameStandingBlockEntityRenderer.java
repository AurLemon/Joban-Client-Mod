package com.lx862.jcm.mod.client.render;

import com.lx862.jcm.mod.block.entity.StationNameStandingBlockEntity;
import com.lx862.jcm.mod.config.JCMClientConfig;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import org.mtr.block.BlockStationNameTallStanding;
import org.mtr.block.IBlock;
import org.mtr.render.RenderStationNameTall;
import org.mtr.render.StoredMatrixTransformations;

public final class StationNameStandingBlockEntityRenderer extends RenderStationNameTall<StationNameStandingBlockEntity> {
    public StationNameStandingBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        super(BlockStationNameTallStanding.WIDTH, BlockStationNameTallStanding.HEIGHT, BlockStationNameTallStanding.OFFSET_Y);
    }

    @Override
    public AABB getRenderBoundingBox(StationNameStandingBlockEntity blockEntity) {
        return new AABB(blockEntity.getBlockPos()).expandTowards(0, 2, 0);
    }

    @Override
    protected void drawStationName(Level level, BlockPos pos, BlockState state, Direction facing,
                                   StoredMatrixTransformations transforms, String name, int color, int shade, int light) {
        if (JCMClientConfig.INSTANCE.disableRendering.value() || state.getValue(IBlock.THIRD) != IBlock.EnumThird.LOWER) return;
        // Compat 1 saves only a lower entity. MTR draws the sign from its middle section.
        BlockPos middlePos = pos.above();
        BlockState middle = level.getBlockState(middlePos);
        if (!middle.is(state.getBlock()) || middle.getValue(IBlock.THIRD) != IBlock.EnumThird.MIDDLE
                || middle.getValue(BlockStateProperties.HORIZONTAL_FACING) != facing) return;
        transforms.add(poses -> poses.translate(0, -1, 0));
        super.drawStationName(level, middlePos, middle, facing, transforms, name, color, shade, light);
    }
}
