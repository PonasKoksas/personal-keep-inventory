package com.personalkeepinv.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.personalkeepinv.PersonalKeepInv;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.WorldSavePath;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class KeepInventoryData {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Set<UUID> keepInventoryPlayers = new HashSet<>();
    private static Path dataFile;

    public static boolean hasKeepInventory(UUID playerUUID) {
        return keepInventoryPlayers.contains(playerUUID);
    }

    public static boolean toggle(UUID playerUUID) {
        if (keepInventoryPlayers.contains(playerUUID)) {
            keepInventoryPlayers.remove(playerUUID);
            return false;
        } else {
            keepInventoryPlayers.add(playerUUID);
            return true;
        }
    }

    public static void enable(UUID playerUUID) { keepInventoryPlayers.add(playerUUID); }
    public static void disable(UUID playerUUID) { keepInventoryPlayers.remove(playerUUID); }

    public static void load(MinecraftServer server) {
        dataFile = server.getSavePath(WorldSavePath.ROOT).resolve("personal_keep_inventory.json");
        if (!Files.exists(dataFile)) {
            PersonalKeepInv.LOGGER.info("[PersonalKeepInv] No save data found, starting fresh.");
            return;
        }
        try (Reader reader = new InputStreamReader(new FileInputStream(dataFile.toFile()), StandardCharsets.UTF_8)) {
            Type listType = new TypeToken<List<String>>() {}.getType();
            List<String> uuidStrings = GSON.fromJson(reader, listType);
            keepInventoryPlayers.clear();
            if (uuidStrings != null) {
                for (String s : uuidStrings) {
                    try { keepInventoryPlayers.add(UUID.fromString(s)); }
                    catch (IllegalArgumentException e) { PersonalKeepInv.LOGGER.warn("[PersonalKeepInv] Bad UUID: {}", s); }
                }
            }
            PersonalKeepInv.LOGGER.info("[PersonalKeepInv] Loaded {} players with keep inventory.", keepInventoryPlayers.size());
        } catch (IOException e) {
            PersonalKeepInv.LOGGER.error("[PersonalKeepInv] Failed to load data!", e);
        }
    }

    public static void save(MinecraftServer server) {
        if (dataFile == null) {
            dataFile = server.getSavePath(WorldSavePath.ROOT).resolve("personal_keep_inventory.json");
        }
        try { Files.createDirectories(dataFile.getParent()); }
        catch (IOException e) { PersonalKeepInv.LOGGER.error("[PersonalKeepInv] Failed to create data dir!", e); return; }

        List<String> uuidStrings = new ArrayList<>();
        for (UUID uuid : keepInventoryPlayers) uuidStrings.add(uuid.toString());

        try (Writer writer = new OutputStreamWriter(new FileOutputStream(dataFile.toFile()), StandardCharsets.UTF_8)) {
            GSON.toJson(uuidStrings, writer);
            PersonalKeepInv.LOGGER.info("[PersonalKeepInv] Saved {} players.", keepInventoryPlayers.size());
        } catch (IOException e) {
            PersonalKeepInv.LOGGER.error("[PersonalKeepInv] Failed to save data!", e);
        }
    }
}
