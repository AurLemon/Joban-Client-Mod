package com.lx862.jcm.mod.item;

import com.lx862.jcm.mod.registry.JCMBlocks;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.mtr.block.IBlock;
import org.mtr.item.ItemPSDAPGBase;

public final class DRLAPGItem extends Item {
    private final ItemKind itemKind;

    public DRLAPGItem(ItemKind itemKind, Properties properties) {
        super(properties);
        this.itemKind = itemKind;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        int horizontalBlocks = itemKind == ItemKind.DOOR ? 2 : 1;
        BlockState blockStateFromItem = getBlockStateFromItem();
        Level level = context.getLevel();
        Direction playerFacing = context.getHorizontalDirection();
        BlockPos startPos = context.getClickedPos().relative(context.getClickedFace());

        for (int x = 0; x < horizontalBlocks; x++) {
            for (int y = 0; y < 2; y++) {
                BlockPos target = startPos.relative(playerFacing.getClockWise(), x).above(y);
                if (level.isOutsideBuildHeight(target) || !level.getWorldBorder().isWithinBounds(target)
                        || !level.hasChunkAt(target)) return InteractionResult.FAIL;
                if (context.getPlayer() != null && (!level.mayInteract(context.getPlayer(), target)
                        || !context.getPlayer().mayUseItemAt(target, context.getClickedFace(), context.getItemInHand()))) {
                    return InteractionResult.FAIL;
                }
            }
        }
        if (ItemPSDAPGBase.blocksNotReplaceable(context, horizontalBlocks, 2, blockStateFromItem.getBlock())) {
            return InteractionResult.FAIL;
        }

        if (level.isClientSide()) return InteractionResult.SUCCESS;
        for (int x = 0; x < horizontalBlocks; x++) {
            BlockPos newPos = startPos.relative(playerFacing.getClockWise(), x);
            for (int y = 0; y < 2; y++) {
                BlockState state = blockStateFromItem
                        .setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING, playerFacing)
                        .setValue(IBlock.HALF, y == 1 ? IBlock.DoubleBlockHalf.UPPER : IBlock.DoubleBlockHalf.LOWER);
                if (itemKind == ItemKind.DOOR) {
                    BlockState doorState = state.setValue(IBlock.SIDE, x == 0 ? IBlock.EnumSide.LEFT : IBlock.EnumSide.RIGHT);
                    level.setBlockAndUpdate(newPos.above(y), doorState);
                } else {
                    level.setBlockAndUpdate(newPos.above(y), state.setValue(IBlock.SIDE_EXTENDED, IBlock.EnumSide.SINGLE));
                }
            }
        }

        if (context.getPlayer() == null || !context.getPlayer().isCreative()) {
            context.getItemInHand().shrink(1);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        String key = switch (itemKind) {
            case DOOR -> "tooltip.mtr.psd_apg_door";
            case GLASS -> "tooltip.mtr.psd_apg_glass";
            case GLASS_END -> "tooltip.mtr.psd_apg_glass_end";
        };
        tooltipComponents.add(Component.translatable(key).withStyle(ChatFormatting.GRAY));
    }

    private BlockState getBlockStateFromItem() {
        return switch (itemKind) {
            case DOOR -> JCMBlocks.APG_DOOR_DRL.get().defaultBlockState();
            case GLASS -> JCMBlocks.APG_GLASS_DRL.get().defaultBlockState();
            case GLASS_END -> JCMBlocks.APG_GLASS_END_DRL.get().defaultBlockState();
        };
    }

    public enum ItemKind {
        DOOR,
        GLASS,
        GLASS_END,
    }
}
