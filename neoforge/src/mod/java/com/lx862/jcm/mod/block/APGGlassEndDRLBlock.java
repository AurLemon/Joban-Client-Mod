package com.lx862.jcm.mod.block;

import com.lx862.jcm.mod.registry.JCMItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.mtr.block.BlockPSDAPGGlassEndBase;

public final class APGGlassEndDRLBlock extends BlockPSDAPGGlassEndBase {
    public APGGlassEndDRLBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public Item asItem() {
        return JCMItems.APG_GLASS_END_DRL.get();
    }
}
