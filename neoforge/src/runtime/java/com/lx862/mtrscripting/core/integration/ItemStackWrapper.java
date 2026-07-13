package com.lx862.mtrscripting.core.integration;

import com.lx862.mtrscripting.core.annotation.ApiInternal;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

public class ItemStackWrapper {
    private final ItemStack itemStack;

    @ApiInternal
    public ItemStackWrapper(ItemStack itemStack) {
        this.itemStack = itemStack;
    }

    public String itemId() {
        return BuiltInRegistries.ITEM.getKey(itemStack.getItem()).toString();
    }

    public String translationId() {
        return itemStack.getDescriptionId();
    }

    public boolean empty() {
        return itemStack.isEmpty();
    }

    public int count() {
        return itemStack.getCount();
    }
}
