package com.lx862.mtrscripting.core.integration;

import com.lx862.mtrscripting.core.annotation.ApiInternal;
import com.lx862.mtrscripting.core.util.ScriptVector3f;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class EntityWrapper {
    private final Entity entity;

    @ApiInternal
    public EntityWrapper(Entity entity) {
        this.entity = entity;
    }

    public String displayName() {
        return entity.getDisplayName().getString();
    }

    public String name() {
        return entity.getName().getString();
    }

    public String uuid() {
        return entity.getStringUUID();
    }

    public boolean hasPermissionLevel(int permLevel) {
        return entity instanceof net.minecraft.world.entity.player.Player player && player.hasPermissions(permLevel);
    }

    public ScriptVector3f pos() {
        return new ScriptVector3f(entity.position());
    }

    public ScriptVector3f smoothPos() {
        float partialTick = Minecraft.getInstance().isPaused() ? 0 : Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
        ScriptVector3f vec = new ScriptVector3f(entity.getPosition(partialTick));
        float eyeHeight = entity instanceof LivingEntity livingEntity ? livingEntity.getEyeHeight() : entity.getEyeHeight();
        vec.sub(new ScriptVector3f(0, eyeHeight, 0));
        return vec;
    }

    public ScriptVector3f blockPos() {
        return new ScriptVector3f(entity.blockPosition());
    }

    public float yaw() {
        float partialTick = Minecraft.getInstance().isPaused() ? 0 : Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
        return entity.getViewYRot(partialTick);
    }

    public float pitch() {
        float partialTick = Minecraft.getInstance().isPaused() ? 0 : Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
        return entity.getViewXRot(partialTick);
    }

    public float bodyYaw() {
        return entity instanceof LivingEntity livingEntity ? livingEntity.yBodyRot : yaw();
    }

    public ScriptVector3f velocity() {
        return new ScriptVector3f(entity.getDeltaMovement());
    }
}
