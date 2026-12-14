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
    /** Face width as a multiple of the mob's hitbox width (clamped so tall/thin mobs still look right). */
    public static double faceSize = 1.0;
    /** Vertical face centre as a fraction of hitbox height (0 = feet, 1 = top). */
    public static double faceHeight = 0.82;
    /** How far in front of the hitbox edge the face floats, in blocks. */
    public static double faceOffset = 0.02;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Path path() { return FabricLoader.getInstance().getConfigDir().resolve("drdonutmobs.json"); }

    public static void load() {
        try {
            if (!Files.exists(path())) { save(); return; }
            JsonObject o = JsonParser.parseString(Files.readString(path())).getAsJsonObject();
            if (o.has("enabled")) enabled = o.get("enabled").getAsBoolean();
            if (o.has("faceSize")) faceSize = o.get("faceSize").getAsDouble();
            if (o.has("faceHeight")) faceHeight = o.get("faceHeight").getAsDouble();
            if (o.has("faceOffset")) faceOffset = o.get("faceOffset").getAsDouble();
            excluded.clear();
            if (o.has("excluded")) o.getAsJsonArray("excluded").forEach(e -> excluded.add(e.getAsString()));
        } catch (Exception e) { DrDonutMobs.LOG.error("Config load failed", e); }
    }

    public static void save() {
        try {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", enabled);
            o.addProperty("faceSize", faceSize);
            o.addProperty("faceHeight", faceHeight);
            o.addProperty("faceOffset", faceOffset);
            JsonArray a = new JsonArray(); excluded.forEach(a::add);
            o.add("excluded", a);
            Files.writeString(path(), GSON.toJson(o));
        } catch (Exception e) { DrDonutMobs.LOG.error("Config save failed", e); }
    }
}
