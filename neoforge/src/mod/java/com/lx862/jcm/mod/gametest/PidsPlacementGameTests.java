package com.lx862.jcm.mod.gametest;

import com.lx862.jcm.mod.Constants;
import com.lx862.jcm.mod.block.JCMPIDSBlock;
import com.lx862.jcm.mod.block.entity.PIDSBlockEntity;
import com.lx862.jcm.mod.block.entity.PIDSProjectorBlockEntity;
import com.lx862.jcm.mod.networking.PidsPayloadHandler;
import com.lx862.jcm.mod.networking.PidsProjectorPayloadHandler;
import com.lx862.jcm.mod.networking.payload.PidsProjectorSavePayload;
import com.lx862.jcm.mod.networking.payload.PidsSavePayload;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.extensions.ICommonPacketListener;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.mtr.registry.Items;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongAVLTreeSet;

@GameTestHolder(Constants.MOD_ID)
public final class PidsPlacementGameTests {
    private static final BlockPos FLOOR_POS = new BlockPos(4, 0, 4);
    private static final BlockPos BLOCK_POS = FLOOR_POS.above();
    private static final BlockPos PLAYER_POS = new BlockPos(4, 1, 2);

    private PidsPlacementGameTests() {
    }

    @GameTest(templateNamespace = Constants.MOD_ID, template = "empty_9x5x9")
    public static void pids1aPlacementCreatesPairedBlocksAndBlockEntities(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        GameTestSequence sequence = helper.startSequence();

        sequence.thenExecute(() -> {
            helper.setBlock(FLOOR_POS, Blocks.STONE);
            placeBlockItem(helper, player, new ItemStack(JCMBlocks.PIDS_1A.get()));
        });
        sequence.thenIdle(1);
        sequence.thenExecute(() -> {
            helper.assertBlockPresent(JCMBlocks.PIDS_1A.get(), BLOCK_POS);

            BlockPos pairedPos = findAdjacentBlock(helper, BLOCK_POS, JCMBlocks.PIDS_1A.get());
            if (pairedPos == null) {
                helper.fail("Expected paired PIDS block after placement", BLOCK_POS);
                return;
            }

            helper.assertBlockEntityData(
                    BLOCK_POS,
                    (PIDSBlockEntity blockEntity) -> "pids_1a".equals(blockEntity.getPIDSType())
                            && "pids_1a".equals(blockEntity.getPresetId())
                            && blockEntity.getCustomMessages().length == 3
                            && blockEntity.getRowHidden().length == 3,
                    () -> "Expected placed PIDS 1A block entity with default preset and row layout");
            helper.assertBlockEntityData(
                    pairedPos,
                    (PIDSBlockEntity blockEntity) -> "pids_1a".equals(blockEntity.getPIDSType())
                            && "pids_1a".equals(blockEntity.getPresetId()),
                    () -> "Expected paired PIDS 1A block entity to mirror the same block type");

            helper.destroyBlock(BLOCK_POS);
            helper.assertBlockNotPresent(JCMBlocks.PIDS_1A.get(), BLOCK_POS);
            helper.assertBlockNotPresent(JCMBlocks.PIDS_1A.get(), pairedPos);
            player.discard();
        });
        sequence.thenSucceed();
    }

    @GameTest(templateNamespace = Constants.MOD_ID, template = "empty_9x5x9")
    public static void pidsPrimaryRendererOwnerFollowsPairForAllHorizontalDirections(GameTestHelper helper) {
        Direction[] horizontalDirections = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
        for (int index = 0; index < horizontalDirections.length; index++) {
            Direction facing = horizontalDirections[index];
            BlockPos first = new BlockPos(1 + index * 2, 1, 4);
            BlockPos second = first.relative(facing);
            helper.setBlock(first, JCMBlocks.PIDS_1A.get().defaultBlockState().setValue(JCMPIDSBlock.FACING, facing));
            helper.setBlock(second, JCMBlocks.PIDS_1A.get().defaultBlockState().setValue(JCMPIDSBlock.FACING, facing.getOpposite()));

            PIDSBlockEntity firstEntity = helper.getBlockEntity(first);
            PIDSBlockEntity secondEntity = helper.getBlockEntity(second);
            if (firstEntity == null || secondEntity == null || firstEntity.isKeyBlock() == secondEntity.isKeyBlock()) {
                helper.fail("Expected exactly one primary PIDS renderer owner for " + facing, first);
            }
        }
        helper.succeed();
    }

    @GameTest(templateNamespace = Constants.MOD_ID, template = "empty_9x5x9")
    public static void mtrPidsPoleCanPlaceOnTopOfPids1A(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        GameTestSequence sequence = helper.startSequence();

        sequence.thenExecute(() -> {
            helper.setBlock(FLOOR_POS, Blocks.STONE);
            placeBlockItem(helper, player, new ItemStack(JCMBlocks.PIDS_1A.get()));
        });
        sequence.thenIdle(1);
        sequence.thenExecute(() -> {
            helper.assertBlockPresent(JCMBlocks.PIDS_1A.get(), BLOCK_POS);

            BlockPos absolutePlayerPos = helper.absolutePos(PLAYER_POS);
            BlockPos absoluteBlockPos = helper.absolutePos(BLOCK_POS);
            ItemStack stack = new ItemStack(org.mtr.registry.Blocks.PIDS_POLE.get());
            player.teleportTo(absolutePlayerPos.getX() + 0.5D, absolutePlayerPos.getY(), absolutePlayerPos.getZ() + 0.5D);
            player.setYRot(180.0F);
            player.setYHeadRot(180.0F);
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);

            InteractionResult result = player.gameMode.useItemOn(
                    player,
                    player.level(),
                    stack,
                    InteractionHand.MAIN_HAND,
                    new BlockHitResult(Vec3.atCenterOf(absoluteBlockPos), Direction.UP, absoluteBlockPos, false));

            if (!result.consumesAction()) {
                helper.fail("Expected MTR PIDS pole placement on top of PIDS1A to consume action, got " + result, BLOCK_POS.above());
            }
        });
        sequence.thenIdle(1);
        sequence.thenExecute(() -> {
            helper.assertBlockPresent(org.mtr.registry.Blocks.PIDS_POLE.get(), BLOCK_POS.above());
            player.discard();
        });
        sequence.thenSucceed();
    }

    @GameTest(templateNamespace = Constants.MOD_ID, template = "empty_9x5x9")
    public static void rvPidsPlacementCreatesPairedBlocksAndFourRowBlockEntities(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        GameTestSequence sequence = helper.startSequence();

        sequence.thenExecute(() -> {
            helper.setBlock(FLOOR_POS, Blocks.STONE);
            placeBlockItem(helper, player, new ItemStack(JCMBlocks.RV_PIDS.get()));
        });
        sequence.thenIdle(1);
        sequence.thenExecute(() -> {
            helper.assertBlockPresent(JCMBlocks.RV_PIDS.get(), BLOCK_POS);

            BlockPos pairedPos = findAdjacentBlock(helper, BLOCK_POS, JCMBlocks.RV_PIDS.get());
            if (pairedPos == null) {
                helper.fail("Expected paired RV PIDS block after placement", BLOCK_POS);
                return;
            }

            helper.assertBlockEntityData(
                    BLOCK_POS,
                    (PIDSBlockEntity blockEntity) -> "rv_pids".equals(blockEntity.getPIDSType())
                            && "rv_pids".equals(blockEntity.getPresetId())
                            && blockEntity.getCustomMessages().length == 4
                            && blockEntity.getRowHidden().length == 4,
                    () -> "Expected placed RV PIDS block entity with default preset and four-row layout");
            helper.assertBlockEntityData(
                    pairedPos,
                    (PIDSBlockEntity blockEntity) -> "rv_pids".equals(blockEntity.getPIDSType())
                            && "rv_pids".equals(blockEntity.getPresetId()),
                    () -> "Expected paired RV PIDS block entity to mirror the same block type");

            helper.destroyBlock(BLOCK_POS);
            helper.assertBlockNotPresent(JCMBlocks.RV_PIDS.get(), BLOCK_POS);
            helper.assertBlockNotPresent(JCMBlocks.RV_PIDS.get(), pairedPos);
            player.discard();
        });
        sequence.thenSucceed();
    }

    @GameTest(templateNamespace = Constants.MOD_ID, template = "empty_9x5x9")
    public static void lcdPidsPlacementCreatesPairedBlocksAndFourRowBlockEntities(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        GameTestSequence sequence = helper.startSequence();

        sequence.thenExecute(() -> {
            helper.setBlock(FLOOR_POS, Blocks.STONE);
            placeBlockItem(helper, player, new ItemStack(JCMBlocks.LCD_PIDS.get()));
        });
        sequence.thenIdle(1);
        sequence.thenExecute(() -> {
            helper.assertBlockPresent(JCMBlocks.LCD_PIDS.get(), BLOCK_POS);

            BlockPos pairedPos = findAdjacentBlock(helper, BLOCK_POS, JCMBlocks.LCD_PIDS.get());
            if (pairedPos == null) {
                helper.fail("Expected paired LCD PIDS block after placement", BLOCK_POS);
                return;
            }

            helper.assertBlockEntityData(
                    BLOCK_POS,
                    (PIDSBlockEntity blockEntity) -> "lcd_pids".equals(blockEntity.getPIDSType())
                            && "lcd_pids".equals(blockEntity.getPresetId())
                            && blockEntity.getCustomMessages().length == 4
                            && blockEntity.getRowHidden().length == 4,
                    () -> "Expected placed LCD PIDS block entity with default preset and four-row layout");
            helper.assertBlockEntityData(
                    pairedPos,
                    (PIDSBlockEntity blockEntity) -> "lcd_pids".equals(blockEntity.getPIDSType())
                            && "lcd_pids".equals(blockEntity.getPresetId()),
                    () -> "Expected paired LCD PIDS block entity to mirror the same block type");

            helper.destroyBlock(BLOCK_POS);
            helper.assertBlockNotPresent(JCMBlocks.LCD_PIDS.get(), BLOCK_POS);
            helper.assertBlockNotPresent(JCMBlocks.LCD_PIDS.get(), pairedPos);
            player.discard();
        });
        sequence.thenSucceed();
    }

    @GameTest(templateNamespace = Constants.MOD_ID, template = "empty_9x5x9")
    public static void projectorPlacementCreatesBlockEntityAndAcceptsProjectorData(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        GameTestSequence sequence = helper.startSequence();

        sequence.thenExecute(() -> {
            helper.setBlock(FLOOR_POS, Blocks.STONE);
            placeBlockItem(helper, player, new ItemStack(JCMBlocks.PIDS_PROJECTOR.get()));
        });
        sequence.thenIdle(1);
        sequence.thenExecute(() -> {
            helper.assertBlockPresent(JCMBlocks.PIDS_PROJECTOR.get(), BLOCK_POS);
            helper.assertBlockEntityData(
                    BLOCK_POS,
                    (PIDSProjectorBlockEntity blockEntity) -> "rv_pids".equals(blockEntity.getPresetId())
                            && "pids_projector".equals(blockEntity.getPIDSType())
                            && blockEntity.getScale() == 1.0D,
                    () -> "Expected projector block entity with default preset and default scale");

            PIDSProjectorBlockEntity blockEntity = helper.getBlockEntity(BLOCK_POS);
            LongAVLTreeSet platformIds = new LongAVLTreeSet();
            platformIds.add(101L);
            platformIds.add(202L);
            blockEntity.setProjectorData(
                    new String[] {"Alpha", "Beta", "Gamma", "Delta"},
                    platformIds,
                    new boolean[] {false, true, false, true},
                    true,
                    "lcd_pids",
                    1.0D,
                    2.0D,
                    3.0D,
                    10.0D,
                    20.0D,
                    30.0D,
                    0.0D);

            helper.assertBlockEntityData(
                    BLOCK_POS,
                    (PIDSProjectorBlockEntity configuredBlockEntity) -> "lcd_pids".equals(configuredBlockEntity.getPresetId())
                            && configuredBlockEntity.platformNumberHidden()
                            && configuredBlockEntity.getPlatformIds().contains(101L)
                            && configuredBlockEntity.getPlatformIds().contains(202L)
                            && "Alpha".equals(configuredBlockEntity.getCustomMessages()[0])
                            && configuredBlockEntity.getRowHidden()[1]
                            && configuredBlockEntity.getScale() == 1.0D
                            && configuredBlockEntity.getOffsetX() == 1.0D
                            && configuredBlockEntity.getRotateY() == 20.0D,
                    () -> "Expected projector block entity to retain configured placement data");
            player.discard();
        });
        sequence.thenSucceed();
    }

    @GameTest(templateNamespace = Constants.MOD_ID, template = "empty_9x5x9")
    public static void pidsSavePayloadUpdatesBothPairedBlockEntities(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        GameTestSequence sequence = helper.startSequence();

        sequence.thenExecute(() -> {
            helper.setBlock(FLOOR_POS, Blocks.STONE);
            placeBlockItem(helper, player, new ItemStack(JCMBlocks.PIDS_1A.get()));
        });
        sequence.thenIdle(1);
        sequence.thenExecute(() -> {
            helper.assertBlockPresent(JCMBlocks.PIDS_1A.get(), BLOCK_POS);

            BlockPos pairedPos = findAdjacentBlock(helper, BLOCK_POS, JCMBlocks.PIDS_1A.get());
            if (pairedPos == null) {
                helper.fail("Expected paired PIDS block before payload save", BLOCK_POS);
                return;
            }

            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BRUSH.get()));
            PidsPayloadHandler.handleSave(
                    new PidsSavePayload(
                            helper.absolutePos(BLOCK_POS),
                            new String[]{"Express", "Airport", "Platform change"},
                            new boolean[]{false, true, false},
                            true,
                            "pids_1a",
                            new long[]{101L, 202L}),
                    new TestPayloadContext(player));

            assertPidsState(helper, BLOCK_POS, "Express", true, "pids_1a", 101L, 202L);
            assertPidsState(helper, pairedPos, "Express", true, "pids_1a", 101L, 202L);
            player.discard();
        });
        sequence.thenSucceed();
    }

    @GameTest(templateNamespace = Constants.MOD_ID, template = "empty_9x5x9")
    public static void rvPidsSilPayloadSaveUpdatesFourRowStateAndDefaultPreset(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        GameTestSequence sequence = helper.startSequence();

        sequence.thenExecute(() -> {
            helper.setBlock(FLOOR_POS, Blocks.STONE);
            placeBlockItem(helper, player, new ItemStack(JCMBlocks.RV_PIDS_SIL_1.get()));
        });
        sequence.thenIdle(1);
        sequence.thenExecute(() -> {
            helper.assertBlockPresent(JCMBlocks.RV_PIDS_SIL_1.get(), BLOCK_POS);

            BlockPos pairedPos = findAdjacentBlock(helper, BLOCK_POS, JCMBlocks.RV_PIDS_SIL_1.get());
            if (pairedPos == null) {
                helper.fail("Expected paired RV PIDS SIL block before payload save", BLOCK_POS);
                return;
            }

            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BRUSH.get()));
            PidsPayloadHandler.handleSave(
                    new PidsSavePayload(
                            helper.absolutePos(BLOCK_POS),
                            new String[]{"Line 1", "{vehicle_station}", "2 min", "Mind the gap"},
                            new boolean[]{false, true, false, true},
                            false,
                            "rv_pids",
                            new long[]{301L, 302L, 303L}),
                    new TestPayloadContext(player));

            assertFourRowPidsState(helper, BLOCK_POS, "rv_pids_sil_1", "rv_pids");
            assertFourRowPidsState(helper, pairedPos, "rv_pids_sil_1", "rv_pids");
            player.discard();
        });
        sequence.thenSucceed();
    }

    @GameTest(templateNamespace = Constants.MOD_ID, template = "empty_9x5x9")
    public static void projectorSavePayloadUpdatesProjectorState(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        GameTestSequence sequence = helper.startSequence();

        sequence.thenExecute(() -> {
            helper.setBlock(FLOOR_POS, Blocks.STONE);
            placeBlockItem(helper, player, new ItemStack(JCMBlocks.PIDS_PROJECTOR.get()));
        });
        sequence.thenIdle(1);
        sequence.thenExecute(() -> {
            helper.assertBlockPresent(JCMBlocks.PIDS_PROJECTOR.get(), BLOCK_POS);

            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BRUSH.get()));
            PidsProjectorPayloadHandler.handleSave(
                    new PidsProjectorSavePayload(
                            helper.absolutePos(BLOCK_POS),
                            new String[]{"Line 1", "Central", "2 min", "Mind the gap"},
                            new boolean[]{false, true, false, false},
                            false,
                            "lcd_pids",
                            new long[]{303L, 404L},
                            1.25D,
                            2.5D,
                            3.75D,
                            10.0D,
                            20.0D,
                            30.0D,
                            1.5D),
                    new TestPayloadContext(player));

            helper.assertBlockEntityData(
                    BLOCK_POS,
                    (PIDSProjectorBlockEntity blockEntity) -> "lcd_pids".equals(blockEntity.getPresetId())
                            && "Line 1".equals(blockEntity.getCustomMessages()[0])
                            && "Mind the gap".equals(blockEntity.getCustomMessages()[3])
                            && blockEntity.getRowHidden()[1]
                            && blockEntity.getPlatformIds().contains(303L)
                            && blockEntity.getPlatformIds().contains(404L)
                            && !blockEntity.platformNumberHidden()
                            && blockEntity.getOffsetX() == 1.25D
                            && blockEntity.getOffsetY() == 2.5D
                            && blockEntity.getOffsetZ() == 3.75D
                            && blockEntity.getRotateX() == 10.0D
                            && blockEntity.getRotateY() == 20.0D
                            && blockEntity.getRotateZ() == 30.0D
                            && blockEntity.getScale() == 1.5D,
                    () -> "Expected projector payload save to persist preset, rows, platforms, and transform data");
            player.discard();
        });
        sequence.thenSucceed();
    }

    @GameTest(templateNamespace = Constants.MOD_ID, template = "empty_9x5x9")
    public static void pidsSavePayloadTruncatesAndClearsMismatchedRowData(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        GameTestSequence sequence = helper.startSequence();

        sequence.thenExecute(() -> {
            helper.setBlock(FLOOR_POS, Blocks.STONE);
            placeBlockItem(helper, player, new ItemStack(JCMBlocks.PIDS_1A.get()));
        });
        sequence.thenIdle(1);
        sequence.thenExecute(() -> {
            helper.assertBlockPresent(JCMBlocks.PIDS_1A.get(), BLOCK_POS);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BRUSH.get()));

            PidsPayloadHandler.handleSave(
                    new PidsSavePayload(
                            helper.absolutePos(BLOCK_POS),
                            new String[]{"Alpha", "Beta", "Gamma"},
                            new boolean[]{true, true, true},
                            false,
                            "pids_1a",
                            new long[]{11L}),
                    new TestPayloadContext(player));

            PidsPayloadHandler.handleSave(
                    new PidsSavePayload(
                            helper.absolutePos(BLOCK_POS),
                            new String[]{"Short", "Keep", "Tail", "Ignored"},
                            new boolean[]{false},
                            true,
                            null,
                            new long[]{22L, 33L}),
                    new TestPayloadContext(player));

            helper.assertBlockEntityData(
                    BLOCK_POS,
                    (PIDSBlockEntity blockEntity) -> "pids_1a".equals(blockEntity.getPresetId())
                            && "Short".equals(blockEntity.getCustomMessages()[0])
                            && "Keep".equals(blockEntity.getCustomMessages()[1])
                            && "Tail".equals(blockEntity.getCustomMessages()[2])
                            && !blockEntity.getRowHidden()[0]
                            && !blockEntity.getRowHidden()[1]
                            && !blockEntity.getRowHidden()[2]
                            && blockEntity.platformNumberHidden()
                            && blockEntity.getPlatformIds().contains(22L)
                            && blockEntity.getPlatformIds().contains(33L),
                    () -> "Expected mismatched PIDS payload data to be truncated safely and clear stale row flags");
            player.discard();
        });
        sequence.thenSucceed();
    }

    @GameTest(templateNamespace = Constants.MOD_ID, template = "empty_9x5x9")
    public static void pidsSavePayloadFallsBackToDefaultPresetWhenPresetIsUnknownOrDisallowed(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        GameTestSequence sequence = helper.startSequence();

        sequence.thenExecute(() -> {
            helper.setBlock(FLOOR_POS, Blocks.STONE);
            placeBlockItem(helper, player, new ItemStack(JCMBlocks.PIDS_1A.get()));
        });
        sequence.thenIdle(1);
        sequence.thenExecute(() -> {
            helper.assertBlockPresent(JCMBlocks.PIDS_1A.get(), BLOCK_POS);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BRUSH.get()));

            PidsPayloadHandler.handleSave(
                    new PidsSavePayload(
                            helper.absolutePos(BLOCK_POS),
                            new String[] {"Alpha", "Beta", "Gamma"},
                            new boolean[] {false, false, false},
                            false,
                            "door_cls_psd",
                            new long[] {55L}),
                    new TestPayloadContext(player));

            helper.assertBlockEntityData(
                    BLOCK_POS,
                    (PIDSBlockEntity blockEntity) -> "pids_1a".equals(blockEntity.getPresetId())
                            && "Alpha".equals(blockEntity.getCustomMessages()[0])
                            && blockEntity.getPlatformIds().contains(55L),
                    () -> "Expected unsupported PIDS preset save to fall back to the block default preset");
            player.discard();
        });
        sequence.thenSucceed();
    }

    @GameTest(templateNamespace = Constants.MOD_ID, template = "empty_9x5x9")
    public static void projectorSavePayloadFallsBackToDefaultPresetWhenPresetIsUnknown(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        GameTestSequence sequence = helper.startSequence();

        sequence.thenExecute(() -> {
            helper.setBlock(FLOOR_POS, Blocks.STONE);
            placeBlockItem(helper, player, new ItemStack(JCMBlocks.PIDS_PROJECTOR.get()));
        });
        sequence.thenIdle(1);
        sequence.thenExecute(() -> {
            helper.assertBlockPresent(JCMBlocks.PIDS_PROJECTOR.get(), BLOCK_POS);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BRUSH.get()));

            PidsProjectorPayloadHandler.handleSave(
                    new PidsProjectorSavePayload(
                            helper.absolutePos(BLOCK_POS),
                            new String[] {"Line 1", "Line 2", "Line 3", "Line 4"},
                            new boolean[] {false, false, false, false},
                            false,
                            "missing_preset",
                            new long[] {808L},
                            0.0D,
                            0.0D,
                            0.0D,
                            0.0D,
                            0.0D,
                            0.0D,
                            1.0D),
                    new TestPayloadContext(player));

            helper.assertBlockEntityData(
                    BLOCK_POS,
                    (PIDSProjectorBlockEntity blockEntity) -> "rv_pids".equals(blockEntity.getPresetId())
                            && "Line 1".equals(blockEntity.getCustomMessages()[0])
                            && blockEntity.getPlatformIds().contains(808L),
                    () -> "Expected projector save with unknown preset to fall back to the projector default preset");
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

    private static BlockPos findAdjacentBlock(GameTestHelper helper, BlockPos origin, Block block) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos candidate = origin.relative(direction);
            if (helper.getBlockState(candidate).is(block)) {
                return candidate;
            }
        }
        return null;
    }

    private static void assertPidsState(
            GameTestHelper helper,
            BlockPos pos,
            String firstMessage,
            boolean hidePlatformNumber,
            String presetId,
            long firstPlatformId,
            long secondPlatformId) {
        helper.assertBlockEntityData(
                pos,
                (PIDSBlockEntity blockEntity) -> presetId.equals(blockEntity.getPresetId())
                        && firstMessage.equals(blockEntity.getCustomMessages()[0])
                        && blockEntity.getRowHidden()[1]
                        && blockEntity.platformNumberHidden() == hidePlatformNumber
                        && blockEntity.getPlatformIds().contains(firstPlatformId)
                        && blockEntity.getPlatformIds().contains(secondPlatformId),
                    () -> "Expected PIDS payload save to update preset, rows, and platforms at " + pos);
    }

    private static void assertFourRowPidsState(
            GameTestHelper helper,
            BlockPos pos,
            String pidsType,
            String presetId) {
        helper.assertBlockEntityData(
                pos,
                (PIDSBlockEntity blockEntity) -> pidsType.equals(blockEntity.getPIDSType())
                        && presetId.equals(blockEntity.getPresetId())
                        && "Line 1".equals(blockEntity.getCustomMessages()[0])
                        && "{vehicle_station}".equals(blockEntity.getCustomMessages()[1])
                        && "2 min".equals(blockEntity.getCustomMessages()[2])
                        && "Mind the gap".equals(blockEntity.getCustomMessages()[3])
                        && !blockEntity.getRowHidden()[0]
                        && blockEntity.getRowHidden()[1]
                        && !blockEntity.getRowHidden()[2]
                        && blockEntity.getRowHidden()[3]
                        && !blockEntity.platformNumberHidden()
                        && blockEntity.getPlatformIds().contains(301L)
                        && blockEntity.getPlatformIds().contains(302L)
                        && blockEntity.getPlatformIds().contains(303L),
                () -> "Expected four-row PIDS payload save to update preset, rows, and platforms at " + pos);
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
