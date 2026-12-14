package com.compacthq.drdonut;

import com.google.gson.*;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;
import java.util.*;

/** Persistent config: config/drdonutmobs.json */
public final class Config {
    public static boolean enabled = true;
    /** Entity type ids to leave alone, e.g. "minecraft:villager" */
    public static Set<String> excluded = new HashSet<>();

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Path path() { return FabricLoader.getInstance().getConfigDir().resolve("drdonutmobs.json"); }

    public static void load() {
        try {
            if (!Files.exists(path())) { save(); return; }
            JsonObject o = JsonParser.parseString(Files.readString(path())).getAsJsonObject();
            if (o.has("enabled")) enabled = o.get("enabled").getAsBoolean();
            excluded.clear();
            if (o.has("excluded")) o.getAsJsonArray("excluded").forEach(e -> excluded.add(e.getAsString()));
        } catch (Exception e) { DrDonutMobs.LOG.error("Config load failed", e); }
    }

    public static void save() {
        try {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", enabled);
            JsonArray a = new JsonArray(); excluded.forEach(a::add);
            o.add("excluded", a);
            Files.writeString(path(), GSON.toJson(o));
        } catch (Exception e) { DrDonutMobs.LOG.error("Config save failed", e); }
    }
}
