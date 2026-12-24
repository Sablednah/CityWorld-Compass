package com.sablednah.cityworldcompass;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.fabricmc.loader.api.FabricLoader;

/**
 * Startup config: how far and how long a search may go ({@code config/cityworld_compass-startup.toml}, the file and
 * the keys the NeoForge lines have). Fabric has no config of its own, so this reads and writes the file itself:
 * {@code key = number} lines, read once as the mod starts. A value outside its range is brought into it, a missing
 * key is added with its default.
 */
public final class Config {

    private static final List<IntValue> VALUES = new ArrayList<>();

    /** One whole-number setting. */
    public static final class IntValue {
        private final String key, comment;
        private final int fallback, min, max;
        private volatile int value;

        private IntValue(String key, int fallback, int min, int max, String comment) {
            this.key = key;
            this.comment = comment;
            this.fallback = fallback;
            this.min = min;
            this.max = max;
            this.value = fallback;
            VALUES.add(this);
        }

        public int get() {
            return this.value;
        }
    }

    public static final IntValue RADIUS = new IntValue("searchRadius", 3000, 160, 20000,
            "How far a search reaches, in blocks.");

    public static final IntValue BUDGET_SECONDS = new IntValue("searchSeconds", 60, 1, 300,
            "The longest a search may run before it gives up, in seconds. It runs off the server thread, and a second try\n"
                    + "goes further: the part of the city plan already worked out is kept.");

    private Config() {
    }

    /** Read the file, then write it back when it was missing or a key was (comments, defaults and ranges with it). */
    static void load() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve(CityWorldCompass.MODID + "-startup.toml");
        Map<String, String> read = new HashMap<>();
        boolean rewrite = !Files.exists(file);
        try {
            if (!rewrite)
                for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                    String text = line.strip();
                    int eq = text.indexOf('=');
                    if (text.isEmpty() || text.startsWith("#") || eq < 0)
                        continue;
                    read.put(text.substring(0, eq).strip(), text.substring(eq + 1).strip());
                }
            for (IntValue v : VALUES) {
                String given = read.get(v.key);
                if (given == null) {
                    rewrite = true;
                    continue;
                }
                try {
                    int parsed = Integer.parseInt(given.replace("_", ""));
                    v.value = Math.max(v.min, Math.min(v.max, parsed));
                    if (v.value != parsed) {
                        CityWorldCompass.LOGGER.warn("CityWorld Compass: {} = {} is outside {} to {}; using {}", v.key, given,
                                v.min, v.max, v.value);
                        rewrite = true;
                    }
                } catch (NumberFormatException e) {
                    CityWorldCompass.LOGGER.warn("CityWorld Compass: {} = {} is not a whole number; using {}", v.key, given,
                            v.fallback);
                    rewrite = true;
                }
            }
            if (rewrite) {
                StringBuilder out = new StringBuilder();
                for (IntValue v : VALUES) {
                    for (String c : v.comment.split("\n"))
                        out.append('#').append(c).append('\n');
                    out.append("# Default: ").append(v.fallback).append('\n');
                    out.append("# Range: ").append(v.min).append(" ~ ").append(v.max).append('\n');
                    out.append(v.key).append(" = ").append(v.value).append('\n');
                }
                Files.createDirectories(file.getParent());
                Files.writeString(file, out.toString(), StandardCharsets.UTF_8);
            }
        } catch (IOException e) {
            CityWorldCompass.LOGGER.error("CityWorld Compass: could not read or write {}; using what was read so far", file, e);
        }
    }
}
