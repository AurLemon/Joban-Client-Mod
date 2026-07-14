package com.lx862.jcm.mod.gametest;

import com.lx862.jcm.mod.Constants;
import com.lx862.jcm.mod.blockentity.ButterflyLightBlockEntity;
import com.lx862.jcm.mod.blockentity.OperatorButtonBlockEntity;
import com.lx862.jcm.mod.blockentity.SubsidyMachineBlockEntity;
import com.lx862.jcm.mod.networking.ButterflyLightPayloadHandler;
import com.lx862.jcm.mod.networking.OperatorButtonPayloadHandler;
import com.lx862.jcm.mod.networking.SubsidyMachinePayloadHandler;
import com.lx862.jcm.mod.networking.payload.ButterflyLightSavePayload;
import com.lx862.jcm.mod.networking.payload.OperatorButtonSavePayload;
import com.lx862.jcm.mod.networking.payload.SubsidyMachineSavePayload;
import com.lx862.jcm.mod.registry.JCMBlocks;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestSequence;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.extensions.ICommonPacketListener;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.mtr.registry.Items;

@GameTestHolder(Constants.MOD_ID)
public final class UtilityBlockGameTests {
    private static final BlockPos FLOOR_POS = new BlockPos(4, 0, 4);
    private static final BlockPos FLOOR_BLOCK_POS = FLOOR_POS.above();
    private static final BlockPos FLOOR_PLAYER_POS = new BlockPos(4, 1, 2);
    private static final BlockPos WALL_SUPPORT_POS = new BlockPos(3, 1, 4);
    private static final BlockPos WALL_BLOCK_POS = WALL_SUPPORT_POS.east();
    private static final BlockPos WALL_PLAYER_POS = new BlockPos(5, 1, 4);

    private UtilityBlockGameTests() {
    }

    @GameTest(templateNamespace = Constants.MOD_ID, template = "empty_9x5x9")
    public static void lightBlocksExposeExpectedLightEmission(GameTestHelper helper) {
        helper.setBlock(FLOOR_BLOCK_POS, JCMBlocks.LIGHT_BLOCK.get().defaultBlockState());
        if (helper.getBlockState(FLOOR_BLOCK_POS).getLightEmission() != 15) {
            helper.fail("Expected light block to emit level 15", FLOOR_BLOCK_POS);
        }

        BlockPos spotLampPos = FLOOR_BLOCK_POS.east();
        helper.setBlock(spotLampPos, JCMBlocks.SPOT_LAMP.get().defaultBlockState());
        if (helper.getBlockState(spotLampPos).getLightEmission() != 15) {
            helper.fail("Expected spot lamp to emit level 15", spotLampPos);
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = Constants.MOD_ID, template = "empty_9x5x9")
    public static void stairsKeepLegacyFacingConvention(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        GameTestSequence sequence = helper.startSequence();

        sequence.thenExecute(() -> {
            helper.setBlock(FLOOR_POS, Blocks.STONE);
            placeFloorBlockItem(helper, player, new ItemStack(JCMBlocks.MTR_STAIRS.get()));
        });
        sequence.thenIdle(1);
        sequence.thenExecute(() -> {
            BlockState state = helper.getBlockState(FLOOR_BLOCK_POS);
            if (state.getValue(BlockStateProperties.HORIZONTAL_FACING) != Direction.SOUTH
                    || state.getValue(BlockStateProperties.STAIRS_SHAPE) != net.minecraft.world.level.block.state.properties.StairsShape.STRAIGHT
                    || state.getValue(BlockStateProperties.HALF) != net.minecraft.world.level.block.state.properties.Half.BOTTOM) {
                helper.fail("Expected MTR stairs to preserve the legacy facing and lower-half placement", FLOOR_BLOCK_POS);
            }
            player.discard();
        });
        sequence.thenSucceed();
    }

    @GameTest(templateNamespace = Constants.MOD_ID, template = "empty_9x5x9")
    public static void waterMachinePlacementCreatesBothHalves(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        GameTestSequence sequence = helper.startSequence();

        sequence.thenExecute(() -> {
            helper.setBlock(FLOOR_POS, Blocks.STONE);
            placeFloorBlockItem(helper, player, new ItemStack(JCMBlocks.WATER_MACHINE.get()));
        });
        sequence.thenIdle(1);
        sequence.thenExecute(() -> {
            helper.assertBlockPresent(JCMBlocks.WATER_MACHINE.get(), FLOOR_BLOCK_POS);
            helper.assertBlockPresent(JCMBlocks.WATER_MACHINE.get(), FLOOR_BLOCK_POS.above());
            if (helper.getBlockState(FLOOR_BLOCK_POS).getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) != DoubleBlockHalf.LOWER
                    || helper.getBlockState(FLOOR_BLOCK_POS.above()).getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) != DoubleBlockHalf.UPPER) {
                helper.fail("Expected water machine lower and upper halves", FLOOR_BLOCK_POS);
            }
            player.discard();
        });
        sequence.thenSucceed();
    }

    @GameTest(templateNamespace = Constants.MOD_ID, template = "empty_9x5x9")
    public static void butterflyLightPlacementCreatesBlockEntityWithDefaults(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        GameTestSequence sequence = helper.startSequence();

        sequence.thenExecute(() -> {
            helper.setBlock(FLOOR_POS, Blocks.STONE);
            placeFloorBlockItem(helper, player, new ItemStack(JCMBlocks.BUTTERFLY_LIGHT.get()));
        });
        sequence.thenIdle(1);
        sequence.thenExecute(() -> {
            helper.assertBlockPresent(JCMBlocks.BUTTERFLY_LIGHT.get(), FLOOR_BLOCK_POS);
            helper.assertBlockEntityData(
                    FLOOR_BLOCK_POS,
                    (ButterflyLightBlockEntity blockEntity) -> blockEntity.getStartBlinkingSeconds() == 10,
                    () -> "Expected butterfly light block entity with default blinking interval");
            player.discard();
        });
        sequence.thenSucceed();
    }

    @GameTest(templateNamespace = Constants.MOD_ID, template = "empty_9x5x9")
    public static void butterflyLightSavePayloadUpdatesBlinkSeconds(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        GameTestSequence sequence = helper.startSequence();

        sequence.thenExecute(() -> {
            helper.setBlock(FLOOR_POS, Blocks.STONE);
            placeFloorBlockItem(helper, player, new ItemStack(JCMBlocks.BUTTERFLY_LIGHT.get()));
        });
        sequence.thenIdle(1);
        sequence.thenExecute(() -> {
            helper.assertBlockPresent(JCMBlocks.BUTTERFLY_LIGHT.get(), FLOOR_BLOCK_POS);

            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BRUSH.get()));
            ButterflyLightPayloadHandler.handleSave(
                    new ButterflyLightSavePayload(helper.absolutePos(FLOOR_BLOCK_POS), 27),
                    new TestPayloadContext(player));

            helper.assertBlockEntityData(
                    FLOOR_BLOCK_POS,
                    (ButterflyLightBlockEntity blockEntity) -> blockEntity.getStartBlinkingSeconds() == 27,
                    () -> "Expected butterfly light payload save to update blinking interval");
            player.discard();
        });
        sequence.thenSucceed();
    }

    @GameTest(templateNamespace = Constants.MOD_ID, template = "empty_9x5x9")
    public static void subsidyMachineWallPlacementCreatesBlockEntityWithDefaults(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        GameTestSequence sequence = helper.startSequence();

        sequence.thenExecute(() -> {
            helper.setBlock(WALL_SUPPORT_POS, Blocks.STONE);
            placeWallMountedBlockItem(helper, player, new ItemStack(JCMBlocks.SUBSIDY_MACHINE.get()));
        });
        sequence.thenIdle(1);
        sequence.thenExecute(() -> {
            helper.assertBlockPresent(JCMBlocks.SUBSIDY_MACHINE.get(), WALL_BLOCK_POS);
            helper.assertBlockEntityData(
                    WALL_BLOCK_POS,
                    (SubsidyMachineBlockEntity blockEntity) ->
                            blockEntity.getSubsidyAmount() == 10 && blockEntity.getCooldown() == 0,
                    () -> "Expected subsidy machine block entity with default amount and cooldown");
            player.discard();
        });
        sequence.thenSucceed();
    }

    @GameTest(templateNamespace = Constants.MOD_ID, template = "empty_9x5x9")
    public static void subsidyMachineSavePayloadUpdatesState(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        GameTestSequence sequence = helper.startSequence();

        sequence.thenExecute(() -> {
            helper.setBlock(WALL_SUPPORT_POS, Blocks.STONE);
            placeWallMountedBlockItem(helper, player, new ItemStack(JCMBlocks.SUBSIDY_MACHINE.get()));
        });
        sequence.thenIdle(1);
        sequence.thenExecute(() -> {
            helper.assertBlockPresent(JCMBlocks.SUBSIDY_MACHINE.get(), WALL_BLOCK_POS);

            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BRUSH.get()));
            SubsidyMachinePayloadHandler.handleSave(
                    new SubsidyMachineSavePayload(helper.absolutePos(WALL_BLOCK_POS), 25, 90),
                    new TestPayloadContext(player));

            helper.assertBlockEntityData(
                    WALL_BLOCK_POS,
                    (SubsidyMachineBlockEntity blockEntity) ->
                            blockEntity.getSubsidyAmount() == 25 && blockEntity.getCooldown() == 90,
                    () -> "Expected subsidy machine payload save to update amount and cooldown");
            player.discard();
        });
        sequence.thenSucceed();
    }

    @GameTest(templateNamespace = Constants.MOD_ID, template = "empty_9x5x9")
    public static void operatorButtonWallPlacementCreatesBlockEntityWithDefaults(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        GameTestSequence sequence = helper.startSequence();

        sequence.thenExecute(() -> {
            helper.setBlock(WALL_SUPPORT_POS, Blocks.STONE);
            placeWallMountedBlockItem(helper, player, new ItemStack(JCMBlocks.OPERATOR_BUTTON.get()));
        });
        sequence.thenIdle(1);
        sequence.thenExecute(() -> {
            helper.assertBlockPresent(JCMBlocks.OPERATOR_BUTTON.get(), WALL_BLOCK_POS);
            helper.assertBlockEntityData(
                    WALL_BLOCK_POS,
                    (OperatorButtonBlockEntity blockEntity) -> {
                        boolean[] requirements = blockEntity.getKeyRequirements();
                        return requirements.length == 4
                                && requirements[0]
                                && requirements[1]
                                && requirements[2]
                                && requirements[3];
                    },
                    () -> "Expected operator button block entity with all key requirements enabled by default");
            player.discard();
        });
        sequence.thenSucceed();
    }

    @GameTest(templateNamespace = Constants.MOD_ID, template = "empty_9x5x9")
    public static void operatorButtonSavePayloadUpdatesKeyRequirements(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        GameTestSequence sequence = helper.startSequence();

        sequence.thenExecute(() -> {
            helper.setBlock(WALL_SUPPORT_POS, Blocks.STONE);
            placeWallMountedBlockItem(helper, player, new ItemStack(JCMBlocks.OPERATOR_BUTTON.get()));
        });
        sequence.thenIdle(1);
        sequence.thenExecute(() -> {
            helper.assertBlockPresent(JCMBlocks.OPERATOR_BUTTON.get(), WALL_BLOCK_POS);

            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BRUSH.get()));
            OperatorButtonPayloadHandler.handleSave(
                    new OperatorButtonSavePayload(helper.absolutePos(WALL_BLOCK_POS), new boolean[]{true, false, true, false}),
                    new TestPayloadContext(player));

            helper.assertBlockEntityData(
                    WALL_BLOCK_POS,
                    (OperatorButtonBlockEntity blockEntity) -> {
                        boolean[] requirements = blockEntity.getKeyRequirements();
                        return requirements.length == 4
                                && requirements[0]
                                && !requirements[1]
                                && requirements[2]
                                && !requirements[3];
                    },
                    () -> "Expected operator button payload save to update key requirements");
            player.discard();
        });
        sequence.thenSucceed();
    }

    private static void placeFloorBlockItem(GameTestHelper helper, ServerPlayer player, ItemStack stack) {
        BlockPos absolutePlayerPos = helper.absolutePos(FLOOR_PLAYER_POS);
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
            helper.fail("Expected floor placement to consume action, got " + result, FLOOR_BLOCK_POS);
        }
    }

    private static void placeWallMountedBlockItem(GameTestHelper helper, ServerPlayer player, ItemStack stack) {
        BlockPos absolutePlayerPos = helper.absolutePos(WALL_PLAYER_POS);
        BlockPos absoluteSupportPos = helper.absolutePos(WALL_SUPPORT_POS);
        player.teleportTo(absolutePlayerPos.getX() + 0.5D, absolutePlayerPos.getY(), absolutePlayerPos.getZ() + 0.5D);
        player.setYRot(90.0F);
        player.setYHeadRot(90.0F);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);

        InteractionResult result = player.gameMode.useItemOn(
                player,
                player.level(),
                stack,
                InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(absoluteSupportPos), Direction.EAST, absoluteSupportPos, false));

        if (!result.consumesAction()) {
            helper.fail("Expected wall placement to consume action, got " + result, WALL_BLOCK_POS);
        }
    }

    record TestPayloadContext(ServerPlayer player) implements IPayloadContext {
        @Override
        public ICommonPacketListener listener() {
            return null;
        }

        @Override
        public CompletableFuture<Void> enqueueWork(Runnable task) {
            task.run();
            return CompletableFuture.completedFuture(null);
        }

        @Override
        public <T> CompletableFuture<T> enqueueWork(Supplier<T> task) {
            return CompletableFuture.completedFuture(task.get());
        }

        @Override
        public PacketFlow flow() {
            return PacketFlow.SERVERBOUND;
        }

        @Override
        public void handle(CustomPacketPayload payload) {
        }

        @Override
        public void finishCurrentTask(net.minecraft.server.network.ConfigurationTask.Type type) {
            throw new UnsupportedOperationException("Not used in GameTests");
        }
    }
}
