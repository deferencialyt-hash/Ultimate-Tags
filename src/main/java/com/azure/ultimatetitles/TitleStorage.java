package com.azure.ultimatetitles;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class TitleStorage {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Map<UUID, TitleData> TITLES = new ConcurrentHashMap<>();
    private static Path file;

    private TitleStorage() {}

    public static void load(MinecraftServer server) {
        TITLES.clear();
        file = server.getWorldPath(LevelResource.ROOT).resolve("ultimate_titles.json");
        if (!Files.exists(file)) return;
        try {
            JsonObject root = GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), JsonObject.class);
            if (root == null) return;
            for (String key : root.keySet()) {
                JsonObject entry = root.getAsJsonObject(key);
                TITLES.put(UUID.fromString(key), new TitleData(entry.get("title").getAsString(), entry.get("color").getAsInt()));
            }
        } catch (Exception exception) {
            System.err.println("[Ultimate Titles] Не удалось загрузить ultimate_titles.json: " + exception.getMessage());
        }
    }

    public static void save() {
        if (file == null) return;
        JsonObject root = new JsonObject();
        TITLES.forEach((uuid, data) -> {
            JsonObject entry = new JsonObject();
            entry.addProperty("title", data.title());
            entry.addProperty("color", data.color());
            root.add(uuid.toString(), entry);
        });
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(root), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            System.err.println("[Ultimate Titles] Не удалось сохранить титулы: " + exception.getMessage());
        }
    }

    public static TitleData get(UUID uuid) { return TITLES.get(uuid); }
    public static void put(UUID uuid, TitleData data) { TITLES.put(uuid, data); save(); }
    public static void remove(UUID uuid) { TITLES.remove(uuid); save(); }
}
