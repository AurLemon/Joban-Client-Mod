package com.lx862.jcm.mod.registry;

import com.lx862.jcm.mod.Constants;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class JCMCreativeTabs {
    private static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Constants.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN =
            CREATIVE_MODE_TABS.register("main", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.jsblock.main"))
                    .icon(() -> new ItemStack(JCMBlocks.MTR_STAIRS.get()))
                    .displayItems((parameters, output) -> {
                        JCMItems.addMainTabItems(output::accept);
                        JCMBlocks.addMainTabItems(output::accept);
                    })
                    .build());

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> PIDS =
            CREATIVE_MODE_TABS.register("pids", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.jsblock.pids"))
                    .icon(() -> new ItemStack(JCMBlocks.RV_PIDS.get()))
                    .displayItems((parameters, output) -> JCMBlocks.addPidsTabItems(output::accept))
                    .build());

    private JCMCreativeTabs() {
    }

    public static void register(IEventBus modEventBus) {
        CREATIVE_MODE_TABS.register(modEventBus);
    }
}
