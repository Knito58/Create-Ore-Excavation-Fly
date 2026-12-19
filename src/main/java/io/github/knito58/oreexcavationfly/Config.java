package io.github.knito58.oreexcavationfly;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Plain JSON config at config/oreexcavationfly.json.
 * Values are clamped on load; unknown or missing keys fall back to defaults.
 */
public class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    // --- vein finder (prospecting radar) ---
    /** Maximum scan range in chunks. */
    public int finderRangeChunks = 16;
    /** Within this many chunks the vein type is revealed. */
    public int finderTypeRangeChunks = 8;
    /** Within this many chunks the exact vein chunk is revealed. */
    public int finderExactRangeChunks = 3;
    /** Use cooldown in ticks. */
    public int finderCooldownTicks = 100;
    /** Radar HUD radius in GUI pixels (client side). */
    public int finderRadarRadius = 64;
    /** Seconds of scanning one coal or charcoal lasts. */
    public int finderSecondsPerCoal = 240;

    /** Radar dot colour (RRGGBB) per vein id, for prospected veins. Client side: every player picks their own. */
    public java.util.Map<String, String> finderVeinColors = new java.util.TreeMap<>(Veins.DEFAULT_COLORS);

    // --- drill and veins ---
    /** Stress impact of the drill in SU per RPM (Create's mechanical drill uses 4). */
    public double drillStressImpact = 8.0;
    /** Dimensions that have ore veins. */
    public java.util.List<String> veinDimensions = java.util.List.of("minecraft:overworld");

    private void clamp() {
        finderRangeChunks = Math.max(1, Math.min(64, finderRangeChunks));
        finderTypeRangeChunks = Math.max(1, Math.min(finderRangeChunks, finderTypeRangeChunks));
        finderExactRangeChunks = Math.max(0, Math.min(finderTypeRangeChunks, finderExactRangeChunks));
        finderCooldownTicks = Math.max(10, Math.min(1000, finderCooldownTicks));
        finderRadarRadius = Math.max(24, Math.min(160, finderRadarRadius));
        finderSecondsPerCoal = Math.max(30, Math.min(1200, finderSecondsPerCoal));
        drillStressImpact = Math.max(0, Math.min(1024, drillStressImpact));
        if (finderVeinColors == null) finderVeinColors = new java.util.TreeMap<>(Veins.DEFAULT_COLORS);
        if (veinDimensions == null) veinDimensions = java.util.List.of("minecraft:overworld");
    }

    private static Config instance = new Config();

    public static Config get() {
        return instance;
    }

    /** True if this dimension has ore veins. */
    public static boolean hasVeins(net.minecraft.world.level.Level level) {
        return instance.veinDimensions.contains(level.dimension().identifier().toString());
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve(OreExcavationFly.MOD_ID + ".json");
    }

    public static void load() {
        Path file = file();
        Config c = new Config();
        if (Files.exists(file)) {
            try (Reader r = Files.newBufferedReader(file)) {
                Config read = GSON.fromJson(r, Config.class);
                if (read != null) c = read;
            } catch (Exception e) {
                OreExcavationFly.LOGGER.warn("Could not read {}, using defaults", file, e);
            }
        }
        c.clamp();
        instance = c;
        save();
    }

    public static void save() {
        try {
            Files.createDirectories(file().getParent());
            try (Writer w = Files.newBufferedWriter(file())) {
                GSON.toJson(instance, w);
            }
        } catch (IOException e) {
            OreExcavationFly.LOGGER.warn("Could not write config", e);
        }
    }
}
