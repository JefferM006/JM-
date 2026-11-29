package dev.jmmeadow;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/** Simple JSON config: config/jm_meadow.json. Block changes need a chunk reload (F3+A) to show. */
public final class MeadowConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static MeadowConfig instance = new MeadowConfig();

    public boolean enabled = true;

    // --- blocks (read when chunks are meshed) ---
    public boolean grass = true;
    /** 0 = no grass, 1 = default, 1.5 = lush. */
    public double grassDensity = 1.0;
    /** Multiplies the chance of every small detail below. 0 = none. */
    public double detailDensity = 1.0;
    public boolean mushrooms = true;
    public boolean ferns = true;
    public boolean dandelionPuffs = true;
    public boolean acorns = true;
    public boolean fallenLeaves = true;
    public boolean moss = true;
    public boolean ants = true;
    public boolean critters = true;

    // --- flying critters (particles, visual only) ---
    public boolean flyers = true;
    public int maxFlyers = 14;
    public int spawnRadius = 24;
    public int despawnDistance = 40;
    public int spawnIntervalTicks = 40;
    /** Approximation based on game time: only spawn during the day. */
    public boolean daytimeOnly = true;

    public static MeadowConfig get() {
        return instance;
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("jm_meadow.json");
    }

    public static void load() {
        Path p = file();
        try {
            if (Files.exists(p)) {
                try (Reader r = Files.newBufferedReader(p)) {
                    MeadowConfig c = GSON.fromJson(r, MeadowConfig.class);
                    if (c != null) instance = c;
                }
            }
            try (Writer w = Files.newBufferedWriter(p)) { // rewrite so new options appear in the file
                GSON.toJson(instance, w);
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("[jm_meadow] could not read/write config, using defaults: " + e);
        }
    }
}
