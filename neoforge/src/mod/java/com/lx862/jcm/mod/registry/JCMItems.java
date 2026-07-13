package com.lx862.jcm.mod.registry;

import com.lx862.jcm.mod.Constants;
import com.lx862.jcm.mod.item.DRLAPGItem;
import java.util.function.Consumer;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class JCMItems {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Constants.MOD_ID);

    public static final DeferredHolder<Item, DRLAPGItem> APG_DOOR_DRL =
            ITEMS.register("apg_door_drl", () -> new DRLAPGItem(DRLAPGItem.ItemKind.DOOR, new Item.Properties()));
    public static final DeferredHolder<Item, DRLAPGItem> APG_GLASS_DRL =
            ITEMS.register("apg_glass_drl", () -> new DRLAPGItem(DRLAPGItem.ItemKind.GLASS, new Item.Properties()));
    public static final DeferredHolder<Item, DRLAPGItem> APG_GLASS_END_DRL =
            ITEMS.register("apg_glass_end_drl", () -> new DRLAPGItem(DRLAPGItem.ItemKind.GLASS_END, new Item.Properties()));

    private JCMItems() {
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        modEventBus.addListener(JCMItems::addCreativeTabItems);
    }

    private static void addCreativeTabItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() != CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            return;
        }

        addMainTabItems(event::accept);
    }

    static void addMainTabItems(Consumer<Item> consumer) {
        consumer.accept(APG_DOOR_DRL.get());
        consumer.accept(APG_GLASS_DRL.get());
        consumer.accept(APG_GLASS_END_DRL.get());
    }
}
