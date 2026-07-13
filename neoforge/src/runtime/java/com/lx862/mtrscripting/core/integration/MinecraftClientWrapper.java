package com.lx862.mtrscripting.core.integration;

import com.lx862.mtrscripting.core.util.ScriptVector3f;
import com.mojang.text2speech.Narrator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.scores.ScoreHolder;

import java.util.List;

@SuppressWarnings("unused")
public class MinecraftClientWrapper {
    private MinecraftClientWrapper() {
    }

    public static boolean worldIsRaining() {
        ClientLevel level = Minecraft.getInstance().level;
        return level != null && level.isRaining();
    }

    public static boolean worldIsThundering() {
        ClientLevel level = Minecraft.getInstance().level;
        return level != null && level.isThundering();
    }

    public static boolean worldIsRainingAt(ScriptVector3f pos) {
        ClientLevel level = Minecraft.getInstance().level;
        return level != null && level.isRainingAt(pos.rawBlockPos());
    }

    public static int worldDayTime() {
        ClientLevel level = Minecraft.getInstance().level;
        return level == null ? 0 : (int) level.getDayTime();
    }

    public static boolean isEmittingRedstonePower(ScriptVector3f pos) {
        for (Direction direction : Direction.values()) {
            if (isEmittingRedstonePower(pos, direction)) return true;
        }
        return false;
    }

    public static boolean isEmittingRedstonePower(ScriptVector3f pos, Direction direction) {
        ClientLevel level = Minecraft.getInstance().level;
        return level != null && level.hasSignal(pos.rawBlockPos(), direction);
    }

    public static void narrate(String message) {
        Minecraft.getInstance().execute(() -> Narrator.getNarrator().say(message, true));
    }

    public static int blockLightAt(ScriptVector3f pos) {
        ClientLevel level = Minecraft.getInstance().level;
        return level == null ? 0 : level.getBrightness(LightLayer.BLOCK, pos.rawBlockPos());
    }

    public static int skyLightAt(ScriptVector3f pos) {
        ClientLevel level = Minecraft.getInstance().level;
        return level == null ? 0 : level.getBrightness(LightLayer.SKY, pos.rawBlockPos());
    }

    public static int lightLevelAt(ScriptVector3f pos) {
        return Math.max(blockLightAt(pos), skyLightAt(pos));
    }

    public static int getRedstoneLevel(ScriptVector3f pos) {
        ClientLevel level = Minecraft.getInstance().level;
        return level == null ? 0 : level.getBestNeighborSignal(pos.rawBlockPos());
    }

    public static PlayerEntityWrapper localPlayer() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player == null ? null : new PlayerEntityWrapper(player);
    }

    public static List<PlayerEntityWrapper> getWorldPlayers() {
        ClientLevel level = Minecraft.getInstance().level;
        LocalPlayer player = Minecraft.getInstance().player;
        if (level == null || player == null) return null;

        int maxDistance = (renderDistance() + 2) * 16;
        return level.players().stream()
                .filter(other -> other.position().distanceTo(player.position()) <= maxDistance)
                .map(PlayerEntityWrapper::new)
                .toList();
    }

    public static Integer getScoreboardScore(String objectiveName, String playerName) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return null;

        var scoreboard = level.getScoreboard();
        var objective = scoreboard.getObjective(objectiveName);
        if (objective == null) return null;
        var score = scoreboard.getPlayerScoreInfo(ScoreHolder.forNameOnly(playerName), objective);
        return score == null ? null : score.value();
    }

    public static boolean gamePaused() {
        return Minecraft.getInstance().isPaused();
    }

    public static void displayMessage(String message, boolean actionBar) {
        displayMessage(Component.literal(message), actionBar);
    }

    public static void displayMessage(VanillaTextWrapper vanillaTextWrapper, boolean actionBar) {
        displayMessage(vanillaTextWrapper.impl(), actionBar);
    }

    public static int renderDistance() {
        return Minecraft.getInstance().options.renderDistance().get();
    }

    public static void spawnParticleInWorld(ResourceLocation particleId, ScriptVector3f pos, ScriptVector3f velocity) {
        spawnParticleInWorld(particleId, pos, velocity, false);
    }

    public static void spawnParticleInWorld(ResourceLocation particleId, ScriptVector3f pos, ScriptVector3f velocity, boolean alwaysSpawn) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;

        ParticleOptions particleEffect = MinecraftParticleData.getData(particleId);
        if (particleEffect == null) {
            throw new IllegalArgumentException("Unknown particle " + particleId + "!");
        }

        Minecraft.getInstance().submit(() -> level.addParticle(
                particleEffect,
                alwaysSpawn,
                pos.x(),
                pos.y(),
                pos.z(),
                velocity.x(),
                velocity.y(),
                velocity.z()
        ));
    }

    private static void displayMessage(Component text, boolean actionBar) {
        Player player = Minecraft.getInstance().player;
        if (player != null) {
            Minecraft.getInstance().execute(() -> player.displayClientMessage(text, actionBar));
        }
    }
}
