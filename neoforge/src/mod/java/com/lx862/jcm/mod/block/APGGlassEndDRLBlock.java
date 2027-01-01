package com.lx862.jcm.mod.block;

import com.lx862.jcm.mod.registry.JCMItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.mtr.block.BlockPSDAPGGlassEndBase;

public final class APGGlassEndDRLBlock extends BlockPSDAPGGlassEndBase {
    public APGGlassEndDRLBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected boolean isAPG() {
        return true;
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (player.isCreative() && !level.isClientSide() && !APGGlassDRLBlock.hasMatchingOwner(level, pos, state)) {
            return state;
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public Item asItem() {
        return JCMItems.APG_GLASS_END_DRL.get();
    }
}
