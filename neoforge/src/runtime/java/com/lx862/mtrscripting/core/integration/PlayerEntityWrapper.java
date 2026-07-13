package com.lx862.mtrscripting.core.integration;

import com.lx862.mtrscripting.core.annotation.ApiInternal;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class PlayerEntityWrapper extends EntityWrapper {
    private final Player playerEntity;

    @ApiInternal
    public PlayerEntityWrapper(Player player) {
        super(player);
        this.playerEntity = player;
    }

    public String playerName() {
        return playerEntity.getGameProfile().getName();
    }

    public boolean isSneaking() {
        return playerEntity.isShiftKeyDown();
    }

    public boolean isSprinting() {
        return playerEntity.isSprinting();
    }

    public boolean isSwimming() {
        return playerEntity.isSwimming();
    }

    public boolean isHoldingItem(ResourceLocation id) {
        return matches(playerEntity.getMainHandItem(), id) || matches(playerEntity.getOffhandItem(), id);
    }

    public ItemStackWrapper mainHandItem() {
        return new ItemStackWrapper(playerEntity.getMainHandItem());
    }

    public ItemStackWrapper offHandItem() {
        return new ItemStackWrapper(playerEntity.getOffhandItem());
    }

    public ItemStackWrapper activeItem() {
        ItemStackWrapper mainHandItem = mainHandItem();
        if(!mainHandItem.empty()) return mainHandItem;
        return offHandItem();
    }

    private static boolean matches(ItemStack itemStack, ResourceLocation id) {
        return net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(itemStack.getItem()).equals(id);
    }
}
