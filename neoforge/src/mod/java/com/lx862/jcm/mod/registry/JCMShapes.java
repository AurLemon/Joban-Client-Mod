package com.lx862.jcm.mod.registry;

import java.util.function.Function;
import net.minecraft.Util;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.mtr.block.IBlock;

final class JCMShapes {
    private static final Function<Direction, VoxelShape> SLOPE = Util.memoize(JCMShapes::slantedCeiling);
    private static final Function<Direction, VoxelShape> BUFFER = Util.memoize(JCMShapes::bufferStop);

    private JCMShapes() {
    }

    static VoxelShape outline(String id, BlockState state, Direction facing) {
        if (id == null || facing == null) {
            return null;
        }

        return switch (id) {
            case "buffer_stop" -> BUFFER.apply(facing);
            case "ceiling_slanted" -> SLOPE.apply(facing);
            case "circle_wall_1",
                    "circle_wall_2",
                    "circle_wall_3",
                    "circle_wall_4",
                    "circle_wall_5",
                    "circle_wall_6",
                    "circle_wall_7" -> Shapes.block();
            case "lrt_inter_car_barrier_left", "lrt_inter_car_barrier_middle", "lrt_inter_car_barrier_right" ->
                    barrier(id, facing, 16);
            case "departure_pole" -> box(6.5, 0, 13, 9.5, 16, 16, facing);
            case "exit_sign_even" -> state.getValue(JCMBlocks.LEFT)
                    ? box(8, 9, 7.9, 16, 16, 8.1, facing)
                    : box(0, 9, 7.9, 8, 16, 8.1, facing);
            case "exit_sign_odd" -> box(0, 9, 7.9, 16, 16, 8.1, facing);
            case "helpline_1", "helpline_2", "helpline_hkwk" -> box(5.5, 0, 0, 10.5, 16, 2, facing);
            case "helpline_standing" -> switch (state.getValue(JCMBlocks.THIRD)) {
                case LOWER, UPPER -> box(4, 0, 7.5, 12, 16, 8.5, facing);
                case MIDDLE -> Shapes.or(
                        box(4, 0, 7.5, 12, 16, 8.5, facing),
                        box(5.5, 0, 8.5, 10.5, 16, 10.5, facing));
            };
            case "helpline_standing_eal" -> switch (state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF)) {
                case LOWER -> box(0, 0, 5.5, 16, 16, 10.5, facing);
                case UPPER -> box(0, 0, 5.5, 16, 24, 10.5, facing);
            };
            case "helpline_standing_tkl" -> switch (state.getValue(JCMBlocks.THIRD)) {
                case LOWER -> box(4, 0, 7.5, 12, 16, 8.5, facing);
                case UPPER -> box(4, 0, 7.5, 12, 20, 8.5, facing);
                case MIDDLE -> Shapes.or(
                        box(4, 0, 7.5, 12, 16, 8.5, facing),
                        box(5.5, 0, 8.5, 10.5, 15, 10.5, facing));
            };
            case "kcr_emg_stop_sign" -> box(0, 0, 6.5, 28, 7, 9.5, facing);
            case "kcr_trespass_sign" -> state.getValue(JCMBlocks.LEFT)
                    ? box(4, 2, 0, 16, 14, 0.1, facing)
                    : box(0, 2, 0, 12, 14, 0.1, facing);
            case "lrt_trespass_sign" -> switch (state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF)) {
                case LOWER -> box(7.5, 0, 7, 8.5, 16, 8, facing);
                case UPPER -> Shapes.or(
                        box(7.5, 0, 7, 8.5, 11, 8, facing),
                        box(5.5, 2, 7, 10.5, 10, 8, facing));
            };
            case "mtr_trespass_sign" -> state.getValue(JCMBlocks.LEFT)
                    ? Shapes.or(
                            box(2, 4, 7.5, 16, 16, 8.5, facing),
                            box(7, 0, 7.5, 8, 16, 8.5, facing))
                    : Shapes.or(
                            box(0, 4, 7.5, 14, 16, 8.5, facing),
                            box(8, 0, 7.5, 9, 16, 8.5, facing));
            case "sil_emg_stop_button", "tml_emg_stop_button" -> switch (state.getValue(JCMBlocks.THIRD)) {
                case LOWER, MIDDLE -> box(4, 0, 7.5, 12, 16, 8.5, facing);
                case UPPER -> box(4, 0, 7.5, 12, 12, 8.5, facing);
            };
            case "station_ceiling_wrl", "station_ceiling_wrl_station_color" -> state.getValue(JCMBlocks.LEFT)
                    ? Shapes.or(
                            box(0.5, 8, 1, 16, 9, 15, facing),
                            box(5.5, 9, 7.5, 6.5, 16, 8.5, facing))
                    : Shapes.or(
                            box(0, 8, 1, 15.5, 9, 15, facing),
                            box(10.5, 9, 7.5, 11.5, 16, 8.5, facing));
            case "station_ceiling_wrl_pole" -> state.getValue(JCMBlocks.LEFT)
                    ? box(5.5, 0, 7.5, 6.5, 16, 8.5, facing)
                    : box(10.5, 0, 7.5, 11.5, 16, 8.5, facing);
            case "station_ceiling_wrl_single", "station_ceiling_wrl_single_station_color" -> Shapes.or(
                    box(0.5, 8, 1, 15.5, 9, 15, facing),
                    box(7.5, 9, 7.5, 8.5, 16, 8.5, facing));
            case "station_ceiling_wrl_single_pole" -> box(7.5, 0, 7.5, 8.5, 16, 8.5, facing);
            case "tcl_emg_stop_button" -> box(4.5, 3, 0, 11.5, 13, 6, facing);
            case "train_model_e44" -> box(0, 0, 3.5, 16, 9, 12.5, facing);
            case "water_machine" -> box(2.5, 0, 2.5, 13.5, 16, 13.5, facing);
            default -> null;
        };
    }

    static VoxelShape collision(String id, Direction facing) {
        return switch (id) {
            case "buffer_stop" -> BUFFER.apply(facing);
            case "ceiling_slanted" -> SLOPE.apply(facing);
            case "lrt_inter_car_barrier_left", "lrt_inter_car_barrier_middle", "lrt_inter_car_barrier_right" ->
                    barrier(id, facing, 24);
            default -> null;
        };
    }

    private static VoxelShape slantedCeiling(Direction facing) {
        // The 45-degree board is two pixels wide. Each strip covers one pixel of depth.
        VoxelShape slope = Shapes.empty();
        for (int z = 0; z < 16; z++) {
            slope = Shapes.or(slope, box(7, 15 - z, z, 9, Math.min(16, 17 - z), z + 1, facing));
        }
        return slope;
    }

    private static VoxelShape bufferStop(Direction facing) {
        // Keep the space between the two rails open and include the far crossbar and lamps.
        return Shapes.or(
                box(-1, 0, 0, 0, 13, 30, facing),
                box(16, 0, 0, 17, 13, 30, facing),
                box(-1.5, 13, 3, 0.5, 14, 30, facing),
                box(15.5, 13, 3, 17.5, 14, 30, facing),
                box(-3.5, 8, 30, 19.5, 14, 31, facing),
                box(0, 2, 29, 16, 3, 30, facing),
                box(0, 12, 3.5, 16, 13, 4.5, facing),
                box(0, 1, -0.5, 16, 2, 0.5, facing),
                box(4.5, 14, 30, 11.5, 16, 31, facing),
                box(4.5, 16, 30, 6.5, 19, 31, facing),
                box(9.5, 16, 30, 11.5, 19, 31, facing));
    }

    private static VoxelShape barrier(String id, Direction facing, int height) {
        // All three blockstates add a clockwise quarter-turn. Preserve fence-height collision.
        Direction rotation = facing.getClockWise();
        VoxelShape posts = Shapes.or(post(12.5, 4, height, rotation), post(12.5, 12, height, rotation));
        return switch (id) {
            case "lrt_inter_car_barrier_left" -> Shapes.or(posts, post(5.5, 14.5, height, rotation));
            case "lrt_inter_car_barrier_right" -> Shapes.or(posts, post(5.5, 1.5, height, rotation));
            default -> posts;
        };
    }

    private static VoxelShape post(double x, double z, int height, Direction rotation) {
        return Shapes.or(box(x - 1.5, 0, z - 1.5, x + 1.5, 1, z + 1.5, rotation),
                box(x - 1, 1, z - 1, x + 1, height, z + 1, rotation));
    }

    private static VoxelShape box(
            double x1,
            double y1,
            double z1,
            double x2,
            double y2,
            double z2,
            Direction facing) {
        return IBlock.getVoxelShapeByDirection(x1, y1, z1, x2, y2, z2, facing);
    }
}
