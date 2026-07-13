package com.lx862.jcm.mod.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.lx862.jcm.mod.Constants;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.LevelResource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class TransactionHistoryManager {
    public static final int MAX_ENTRY_LIMIT = 50;
    private static final Logger LOGGER = LoggerFactory.getLogger(TransactionHistoryManager.class);

    private TransactionHistoryManager() {
    }

    public static List<TransactionEntry> getLogs(ServerPlayer player) {
        Path savePath = getSavePath(player);
        ensureDirectory(savePath);

        List<TransactionEntry> entries = new ArrayList<>();
        try {
            if (Files.exists(savePath)) {
                String content = Files.readString(savePath);
                JsonObject jsonObject = JsonParser.parseString(content).getAsJsonObject();
                JsonArray entryArray = jsonObject.getAsJsonArray("entries");
                if (entryArray != null) {
                    for (JsonElement element : entryArray) {
                        JsonObject entryObject = element.getAsJsonObject();
                        entries.add(new TransactionEntry(
                                entryObject.get("source").getAsString(),
                                entryObject.get("amount").getAsLong(),
                                entryObject.get("time").getAsLong()));
                    }
                }
            }
        } catch (Exception exception) {
            LOGGER.warn("Failed to read transaction history for {}", player.getUUID(), exception);
        }

        entries.sort((left, right) -> Long.compare(right.time(), left.time()));
        if (entries.size() > MAX_ENTRY_LIMIT) {
            return new ArrayList<>(entries.subList(0, MAX_ENTRY_LIMIT));
        }
        return entries;
    }

    public static void appendEntry(Player player, TransactionEntry newEntry) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }

        List<TransactionEntry> entries = getLogs(serverPlayer);
        entries.add(newEntry);
        entries.sort((left, right) -> Long.compare(right.time(), left.time()));
        while (entries.size() > MAX_ENTRY_LIMIT) {
            entries.remove(entries.size() - 1);
        }

        JsonObject jsonObject = new JsonObject();
        JsonArray entryArray = new JsonArray();
        for (TransactionEntry entry : entries) {
            JsonObject entryObject = new JsonObject();
            entryObject.addProperty("source", entry.source());
            entryObject.addProperty("amount", entry.amount());
            entryObject.addProperty("time", entry.time());
            entryArray.add(entryObject);
        }
        jsonObject.add("entries", entryArray);

        Path savePath = getSavePath(serverPlayer);
        ensureDirectory(savePath);
        try {
            Files.writeString(savePath, jsonObject.toString());
        } catch (Exception exception) {
            LOGGER.warn("Failed to save transaction history for {}", serverPlayer.getUUID(), exception);
        }
    }

    private static Path getSavePath(ServerPlayer player) {
        return player.server.getWorldPath(LevelResource.ROOT)
                .resolve(Constants.MOD_ID)
                .resolve("player_data")
                .resolve(player.getStringUUID() + ".json");
    }

    private static void ensureDirectory(Path savePath) {
        try {
            Path parent = savePath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
        } catch (Exception exception) {
            LOGGER.warn("Failed to prepare transaction history directory {}", savePath, exception);
        }
    }
}
