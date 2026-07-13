package com.lx862.jcm.mod.gametest;

import com.lx862.jcm.mod.Constants;
import com.lx862.jcm.mod.blockentity.SoundLooperBlockEntity;
import com.lx862.jcm.mod.networking.SoundLooperPayloadHandler;
import com.lx862.jcm.mod.networking.payload.SoundLooperSavePayload;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import org.mtr.registry.Items;

@GameTestHolder(Constants.MOD_ID)
public final class SoundLooperGameTests {
    private static final BlockPos FLOOR_POS = new BlockPos(4, 0, 4);
    private static final BlockPos BLOCK_POS = FLOOR_POS.above();
    private static final BlockPos PLAYER_POS = new BlockPos(4, 1, 2);

    private SoundLooperGameTests() {
    }

    @GameTest(templateNamespace = Constants.MOD_ID, template = "empty_9x5x9")
    public static void soundLooperItemPlacementCreatesBlockEntity(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        GameTestSequence sequence = helper.startSequence();

        sequence.thenExecute(() -> {
            helper.setBlock(FLOOR_POS, Blocks.STONE);
            placeBlockItem(helper, player, new ItemStack(JCMBlocks.SOUND_LOOPER.get()));
        });
        sequence.thenIdle(1);
        sequence.thenExecute(() -> {
            helper.assertBlockPresent(JCMBlocks.SOUND_LOOPER.get(), BLOCK_POS);
            helper.assertBlockEntityData(
                    BLOCK_POS,
                    (SoundLooperBlockEntity blockEntity) -> blockEntity.getRepeatTick() == 20
                            && blockEntity.getVolume() == 1.0F
                            && blockEntity.getSoundCategory() == 0
                            && blockEntity.getCorner1().equals(BlockPos.ZERO)
                            && blockEntity.getCorner2().equals(BlockPos.ZERO),
                    () -> "Expected Sound Looper placement to create block entity with default state");
            player.discard();
        });
        sequence.thenSucceed();
    }

    @GameTest(templateNamespace = Constants.MOD_ID, template = "empty_9x5x9")
    public static void soundLooperSavePayloadSanitizesInvalidState(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        GameTestSequence sequence = helper.startSequence();

        sequence.thenExecute(() -> {
            helper.setBlock(FLOOR_POS, Blocks.STONE);
            placeBlockItem(helper, player, new ItemStack(JCMBlocks.SOUND_LOOPER.get()));
        });
        sequence.thenIdle(1);
        sequence.thenExecute(() -> {
            helper.assertBlockPresent(JCMBlocks.SOUND_LOOPER.get(), BLOCK_POS);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BRUSH.get()));

            SoundLooperPayloadHandler.handleSave(
                    new SoundLooperSavePayload(
                            helper.absolutePos(BLOCK_POS),
                            null,
                            null,
                            null,
                            -1,
                            -20,
                            Float.NaN,
                            true,
                            true),
                    new PidsPlacementGameTests.TestPayloadContext(player));

            helper.assertBlockEntityData(
                    BLOCK_POS,
                    (SoundLooperBlockEntity blockEntity) -> "".equals(blockEntity.getSoundId())
                            && blockEntity.getSoundCategory() == 6
                            && blockEntity.getRepeatTick() == 1
                            && blockEntity.getVolume() == 1.0F
                            && blockEntity.isNeedRedstone()
                            && blockEntity.isLimitRange()
                            && blockEntity.getCorner1().equals(BlockPos.ZERO)
                            && blockEntity.getCorner2().equals(BlockPos.ZERO),
                    () -> "Expected Sound Looper payload save to sanitize invalid values instead of persisting broken state");
            player.discard();
        });
        sequence.thenSucceed();
    }

    @GameTest(templateNamespace = Constants.MOD_ID, template = "empty_9x5x9")
    public static void eyecandyItemUseConsumesPlacementWithoutPlacingHeldBlock(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        GameTestSequence sequence = helper.startSequence();
        BlockPos eastFloorPos = FLOOR_POS.east();
        BlockPos expectedPlacementPos = BLOCK_POS.east();

        sequence.thenExecute(() -> {
            helper.setBlock(FLOOR_POS, Blocks.STONE);
            helper.setBlock(eastFloorPos, Blocks.STONE);
            helper.setBlock(BLOCK_POS, org.mtr.registry.Blocks.EYE_CANDY.get());
            helper.assertBlockEntityData(
                    BLOCK_POS,
                    (org.mtr.block.BlockEyeCandy.EyeCandyBlockEntity blockEntity) -> {
                        blockEntity.setData("teapot", 0, 0, 0, 0, 0, 0, false);
                        return true;
                    },
                    () -> "Expected EyeCandy block entity to exist before testing item use");
        });
        sequence.thenExecute(() -> {
            ItemStack stack = new ItemStack(net.minecraft.world.level.block.Blocks.DIRT);
            InteractionResult result = useItemOnBlockFace(helper, player, stack, BLOCK_POS, Direction.EAST);
            if (!result.consumesAction()) {
                helper.fail("Expected EyeCandy item use to consume action, got " + result, expectedPlacementPos);
            }
        });
        sequence.thenIdle(1);
        sequence.thenExecute(() -> {
            helper.assertBlockPresent(org.mtr.registry.Blocks.EYE_CANDY.get(), BLOCK_POS);
            helper.assertBlockNotPresent(net.minecraft.world.level.block.Blocks.DIRT, expectedPlacementPos);
            player.discard();
        });
        sequence.thenSucceed();
    }

    private static void placeBlockItem(GameTestHelper helper, ServerPlayer player, ItemStack stack) {
        BlockPos absolutePlayerPos = helper.absolutePos(PLAYER_POS);
        BlockPos absoluteFloorPos = helper.absolutePos(FLOOR_POS);
        player.teleportTo(absolutePlayerPos.getX() + 0.5D, absolutePlayerPos.getY(), absolutePlayerPos.getZ() + 0.5D);
        player.setYRot(180.0F);
        player.setYHeadRot(180.0F);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);

        InteractionResult result = player.gameMode.useItemOn(
                player,
                player.level(),
                stack,
                InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(absoluteFloorPos), Direction.UP, absoluteFloorPos, false));

        if (!result.consumesAction()) {
            helper.fail("Expected placement to consume action, got " + result, BLOCK_POS);
        }
    }

    private static InteractionResult useItemOnBlockFace(GameTestHelper helper, ServerPlayer player, ItemStack stack, BlockPos targetPos, Direction face) {
        BlockPos absolutePlayerPos = helper.absolutePos(PLAYER_POS);
        BlockPos absoluteTargetPos = helper.absolutePos(targetPos);
        player.teleportTo(absolutePlayerPos.getX() + 0.5D, absolutePlayerPos.getY(), absolutePlayerPos.getZ() + 0.5D);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        return player.gameMode.useItemOn(
                player,
                player.level(),
                stack,
                InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(absoluteTargetPos), face, absoluteTargetPos, false));
    }
}
