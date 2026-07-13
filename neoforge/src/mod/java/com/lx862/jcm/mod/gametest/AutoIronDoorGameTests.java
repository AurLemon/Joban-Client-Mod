package com.lx862.jcm.mod.gametest;

import com.lx862.jcm.mod.Constants;
import com.lx862.jcm.mod.registry.JCMBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestSequence;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.neoforge.gametest.GameTestHolder;

@GameTestHolder(Constants.MOD_ID)
public final class AutoIronDoorGameTests {
    private static final BlockPos DOOR_LOWER_POS = new BlockPos(4, 1, 4);
    private static final BlockPos DOOR_UPPER_POS = DOOR_LOWER_POS.above();
    private static final BlockPos PLAYER_NEAR_POS = new BlockPos(4, 1, 2);
    private static final BlockPos PLAYER_FAR_POS = new BlockPos(8, 1, 8);

    private AutoIronDoorGameTests() {
    }

    @GameTest(templateNamespace = Constants.MOD_ID, template = "empty_9x5x9")
    public static void autoIronDoorOpensAndClosesForNearbyPlayer(GameTestHelper helper) {
        BlockState lowerState = JCMBlocks.AUTO_IRON_DOOR
                .get()
                .defaultBlockState()
                .setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER)
                .setValue(BlockStateProperties.HORIZONTAL_FACING, net.minecraft.core.Direction.NORTH)
                .setValue(BlockStateProperties.DOOR_HINGE, DoorHingeSide.LEFT)
                .setValue(BlockStateProperties.OPEN, false)
                .setValue(BlockStateProperties.POWERED, false);
        BlockState upperState = lowerState
                .setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER);

        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        GameTestSequence sequence = helper.startSequence();

        sequence.thenExecute(() -> {
            helper.setBlock(DOOR_LOWER_POS, lowerState);
            helper.setBlock(DOOR_UPPER_POS, upperState);
            helper.assertBlockProperty(DOOR_LOWER_POS, BlockStateProperties.OPEN, false);
            helper.assertBlockProperty(DOOR_UPPER_POS, BlockStateProperties.OPEN, false);

            BlockPos absoluteNearPos = helper.absolutePos(PLAYER_NEAR_POS);
            player.teleportTo(absoluteNearPos.getX() + 0.5, absoluteNearPos.getY(), absoluteNearPos.getZ() + 0.5);
        });
        sequence.thenIdle(2);
        sequence.thenExecute(() -> {
            helper.assertBlockProperty(DOOR_LOWER_POS, BlockStateProperties.OPEN, true);
            helper.assertBlockProperty(DOOR_UPPER_POS, BlockStateProperties.OPEN, true);

            BlockPos absoluteFarPos = helper.absolutePos(PLAYER_FAR_POS);
            player.teleportTo(absoluteFarPos.getX() + 0.5, absoluteFarPos.getY(), absoluteFarPos.getZ() + 0.5);
        });
        sequence.thenIdle(2);
        sequence.thenExecute(() -> {
            helper.assertBlockProperty(DOOR_LOWER_POS, BlockStateProperties.OPEN, false);
            helper.assertBlockProperty(DOOR_UPPER_POS, BlockStateProperties.OPEN, false);
            player.discard();
        });
        sequence.thenSucceed();
    }
}
