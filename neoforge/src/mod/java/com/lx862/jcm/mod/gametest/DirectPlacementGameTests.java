package com.lx862.jcm.mod.gametest;

import com.lx862.jcm.mod.Constants;
import com.lx862.jcm.mod.block.FareSaverBlock;
import com.lx862.jcm.mod.registry.JCMBlocks;
import com.lx862.jcm.mod.registry.JCMItems;
import java.util.ArrayList;
import java.util.List;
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
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import org.mtr.block.IBlock;

@GameTestHolder(Constants.MOD_ID)
public final class DirectPlacementGameTests {
    private static final BlockPos FLOOR_POS = new BlockPos(4, 0, 4);
    private static final BlockPos BLOCK_POS = FLOOR_POS.above();
    private static final BlockPos PLAYER_POS = new BlockPos(4, 1, 2);

    private DirectPlacementGameTests() {
    }

    @GameTest(templateNamespace = Constants.MOD_ID, template = "empty_9x5x9")
    public static void autoIronDoorItemPlacementCreatesTwoTallDoor(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        GameTestSequence sequence = helper.startSequence();

        sequence.thenExecute(() -> {
            helper.setBlock(FLOOR_POS, Blocks.STONE);
            placeItemOnTop(helper, player, new ItemStack(JCMBlocks.AUTO_IRON_DOOR.get()));
        });
        sequence.thenIdle(1);
        sequence.thenExecute(() -> {
            helper.assertBlockPresent(JCMBlocks.AUTO_IRON_DOOR.get(), BLOCK_POS);
            helper.assertBlockPresent(JCMBlocks.AUTO_IRON_DOOR.get(), BLOCK_POS.above());
            helper.assertBlockProperty(BLOCK_POS, BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER);
            helper.assertBlockProperty(BLOCK_POS.above(), BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER);

            helper.destroyBlock(BLOCK_POS);
            helper.assertBlockNotPresent(JCMBlocks.AUTO_IRON_DOOR.get(), BLOCK_POS);
            helper.assertBlockNotPresent(JCMBlocks.AUTO_IRON_DOOR.get(), BLOCK_POS.above());
            player.discard();
        });
        sequence.thenSucceed();
    }

    @GameTest(templateNamespace = Constants.MOD_ID, template = "empty_9x5x9")
    public static void mtrEnquiryMachineItemPlacementCreatesLowerAndUpperHalves(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        GameTestSequence sequence = helper.startSequence();

        sequence.thenExecute(() -> {
            helper.setBlock(FLOOR_POS, Blocks.STONE);
            placeItemOnTop(helper, player, new ItemStack(JCMBlocks.MTR_ENQUIRY_MACHINE.get()));
        });
        sequence.thenIdle(1);
        sequence.thenExecute(() -> {
            helper.assertBlockPresent(JCMBlocks.MTR_ENQUIRY_MACHINE.get(), BLOCK_POS);
            helper.assertBlockPresent(JCMBlocks.MTR_ENQUIRY_MACHINE.get(), BLOCK_POS.above());
            helper.assertBlockProperty(BLOCK_POS, BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER);
            helper.assertBlockProperty(BLOCK_POS.above(), BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER);

            helper.destroyBlock(BLOCK_POS.above());
            helper.assertBlockNotPresent(JCMBlocks.MTR_ENQUIRY_MACHINE.get(), BLOCK_POS);
            helper.assertBlockNotPresent(JCMBlocks.MTR_ENQUIRY_MACHINE.get(), BLOCK_POS.above());
            player.discard();
        });
        sequence.thenSucceed();
    }

    @GameTest(templateNamespace = Constants.MOD_ID, template = "empty_9x5x9")
    public static void fareSaverItemPlacementCreatesThreePartStructure(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        GameTestSequence sequence = helper.startSequence();

        sequence.thenExecute(() -> {
            helper.setBlock(FLOOR_POS, Blocks.STONE);
            placeItemOnTop(helper, player, new ItemStack(JCMBlocks.FARE_SAVER.get()));
        });
        sequence.thenIdle(1);
        sequence.thenExecute(() -> {
            List<BlockPos> fareSaverParts = findVerticalStructure(helper, BLOCK_POS, JCMBlocks.FARE_SAVER.get(), 3);
            if (fareSaverParts.size() != 3) {
                helper.fail("Expected Fare Saver item to place three vertical blocks, got " + fareSaverParts.size(), BLOCK_POS);
                return;
            }

            BlockPos entityPos = findBlockEntityPosition(helper, fareSaverParts);
            if (entityPos == null) {
                helper.fail("Expected Fare Saver placement to create at least one block entity", BLOCK_POS);
                return;
            }

            helper.assertBlockEntityData(
                    entityPos,
                    (com.lx862.jcm.mod.blockentity.FareSaverBlockEntity fareSaver) ->
                            "$".equals(fareSaver.getPrefix()) && fareSaver.getDiscount() == 2,
                    () -> "Expected Fare Saver block entity with legacy default values after direct item placement");
            player.discard();
        });
        sequence.thenSucceed();
    }

    @GameTest(templateNamespace = Constants.MOD_ID, template = "empty_9x5x9")
    public static void drlApgDoorItemPlacementCreatesTwoWideTwoTallStructure(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        GameTestSequence sequence = helper.startSequence();

        sequence.thenExecute(() -> {
            helper.setBlock(FLOOR_POS, Blocks.STONE);
            placeItemOnTop(helper, player, new ItemStack(JCMItems.APG_DOOR_DRL.get()));
        });
        sequence.thenIdle(1);
        sequence.thenExecute(() -> {
            List<BlockPos> lowerParts = findHorizontalStructure(helper, BLOCK_POS, JCMBlocks.APG_DOOR_DRL.get());
            if (lowerParts.size() != 2) {
                helper.fail("Expected DRL APG door item to place two lower blocks, got " + lowerParts.size(), BLOCK_POS);
                return;
            }

            for (BlockPos lowerPos : lowerParts) {
                helper.assertBlockPresent(JCMBlocks.APG_DOOR_DRL.get(), lowerPos);
                helper.assertBlockPresent(JCMBlocks.APG_DOOR_DRL.get(), lowerPos.above());
            }

            player.discard();
        });
        sequence.thenSucceed();
    }

    @GameTest(templateNamespace = Constants.MOD_ID, template = "empty_9x5x9")
    public static void drlApgGlassItemPlacementCreatesSingleTwoTallStructure(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        GameTestSequence sequence = helper.startSequence();

        sequence.thenExecute(() -> {
            helper.setBlock(FLOOR_POS, Blocks.STONE);
            placeItemOnTop(helper, player, new ItemStack(JCMItems.APG_GLASS_DRL.get()));
        });
        sequence.thenIdle(1);
        sequence.thenExecute(() -> {
            helper.assertBlockPresent(JCMBlocks.APG_GLASS_DRL.get(), BLOCK_POS);
            helper.assertBlockPresent(JCMBlocks.APG_GLASS_DRL.get(), BLOCK_POS.above());
            helper.assertBlockProperty(BLOCK_POS, IBlock.HALF, IBlock.DoubleBlockHalf.LOWER);
            helper.assertBlockProperty(BLOCK_POS.above(), IBlock.HALF, IBlock.DoubleBlockHalf.UPPER);
            player.discard();
        });
        sequence.thenSucceed();
    }

    @GameTest(templateNamespace = Constants.MOD_ID, template = "empty_9x5x9")
    public static void drlApgGlassEndItemPlacementCreatesSingleTwoTallStructure(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        GameTestSequence sequence = helper.startSequence();

        sequence.thenExecute(() -> {
            helper.setBlock(FLOOR_POS, Blocks.STONE);
            placeItemOnTop(helper, player, new ItemStack(JCMItems.APG_GLASS_END_DRL.get()));
        });
        sequence.thenIdle(1);
        sequence.thenExecute(() -> {
            helper.assertBlockPresent(JCMBlocks.APG_GLASS_END_DRL.get(), BLOCK_POS);
            helper.assertBlockPresent(JCMBlocks.APG_GLASS_END_DRL.get(), BLOCK_POS.above());
            helper.assertBlockProperty(BLOCK_POS, IBlock.HALF, IBlock.DoubleBlockHalf.LOWER);
            helper.assertBlockProperty(BLOCK_POS.above(), IBlock.HALF, IBlock.DoubleBlockHalf.UPPER);
            player.discard();
        });
        sequence.thenSucceed();
    }

    private static void placeItemOnTop(GameTestHelper helper, ServerPlayer player, ItemStack stack) {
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

    private static List<BlockPos> findHorizontalStructure(GameTestHelper helper, BlockPos origin, Block block) {
        List<BlockPos> positions = new ArrayList<>();
        if (helper.getBlockState(origin).is(block)) {
            positions.add(origin);
        }
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos candidate = origin.relative(direction);
            if (helper.getBlockState(candidate).is(block)) {
                positions.add(candidate);
            }
        }
        return positions;
    }

    private static List<BlockPos> findVerticalStructure(GameTestHelper helper, BlockPos origin, Block block, int expectedHeight) {
        List<BlockPos> positions = new ArrayList<>();
        for (int i = 0; i < expectedHeight; i++) {
            BlockPos candidate = origin.above(i);
            if (helper.getBlockState(candidate).is(block)) {
                positions.add(candidate);
            }
        }
        return positions;
    }

    private static BlockPos findBlockEntityPosition(GameTestHelper helper, List<BlockPos> positions) {
        for (BlockPos pos : positions) {
            if (helper.getLevel().getBlockEntity(helper.absolutePos(pos)) != null) {
                return pos;
            }
        }
        return null;
    }
}
