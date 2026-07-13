package com.lx862.jcm.mod.gametest;

import com.lx862.jcm.mod.Constants;
import com.lx862.jcm.mod.registry.JCMBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestSequence;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;

@GameTestHolder(Constants.MOD_ID)
public final class InteractionPassThroughGameTests {
    private static final BlockPos FLOOR_POS = new BlockPos(4, 0, 4);
    private static final BlockPos BLOCK_POS = FLOOR_POS.above();
    private static final BlockPos PLAYER_POS = new BlockPos(4, 1, 2);

    private InteractionPassThroughGameTests() {
    }

    @GameTest(templateNamespace = Constants.MOD_ID, template = "directplacementgametests.empty_9x5x9")
    public static void pidsProjectorAllowsHeldBlockPlacementWithoutBrush(GameTestHelper helper) {
        assertHeldBlockPlacementPassesThrough(helper, JCMBlocks.PIDS_PROJECTOR.get(), Direction.EAST);
    }

    @GameTest(templateNamespace = Constants.MOD_ID, template = "directplacementgametests.empty_9x5x9")
    public static void soundLooperAllowsHeldBlockPlacementWithoutBrush(GameTestHelper helper) {
        assertHeldBlockPlacementPassesThrough(helper, JCMBlocks.SOUND_LOOPER.get(), Direction.EAST);
    }

    @GameTest(templateNamespace = Constants.MOD_ID, template = "directplacementgametests.empty_9x5x9")
    public static void butterflyLightAllowsHeldBlockPlacementWithoutBrush(GameTestHelper helper) {
        assertHeldBlockPlacementPassesThrough(helper, JCMBlocks.BUTTERFLY_LIGHT.get(), Direction.SOUTH);
    }

    @GameTest(templateNamespace = Constants.MOD_ID, template = "directplacementgametests.empty_9x5x9")
    public static void kcrStationNameSignAllowsHeldBlockPlacementWithoutBrush(GameTestHelper helper) {
        assertHeldBlockPlacementPassesThrough(helper, JCMBlocks.KCR_NAME_SIGN.get(), Direction.EAST);
    }

    private static void assertHeldBlockPlacementPassesThrough(GameTestHelper helper, Block targetBlock, Direction face) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        GameTestSequence sequence = helper.startSequence();
        BlockPos expectedPlacementPos = BLOCK_POS.relative(face);

        sequence.thenExecute(() -> {
            helper.setBlock(FLOOR_POS, Blocks.STONE);
            helper.setBlock(expectedPlacementPos.below(), Blocks.STONE);
            helper.setBlock(BLOCK_POS, targetBlock);
        });
        sequence.thenExecute(() -> {
            ItemStack stack = new ItemStack(Blocks.DIRT);
            InteractionResult result = useItemOnBlockFace(helper, player, stack, BLOCK_POS, face);
            if (!result.consumesAction()) {
                helper.fail("Expected held block placement to consume action, got " + result, expectedPlacementPos);
            }
        });
        sequence.thenIdle(1);
        sequence.thenExecute(() -> {
            helper.assertBlockPresent(targetBlock, BLOCK_POS);
            helper.assertBlockPresent(Blocks.DIRT, expectedPlacementPos);
            player.discard();
        });
        sequence.thenSucceed();
    }

    private static InteractionResult useItemOnBlockFace(GameTestHelper helper, ServerPlayer player, ItemStack stack, BlockPos targetPos, Direction face) {
        BlockPos absolutePlayerPos = helper.absolutePos(PLAYER_POS);
        BlockPos absoluteTargetPos = helper.absolutePos(targetPos);
        player.teleportTo(absolutePlayerPos.getX() + 0.5D, absolutePlayerPos.getY(), absolutePlayerPos.getZ() + 0.5D);
        player.setYRot(180.0F);
        player.setYHeadRot(180.0F);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        return player.gameMode.useItemOn(
                player,
                player.level(),
                stack,
                InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(absoluteTargetPos), face, absoluteTargetPos, false));
    }
}
