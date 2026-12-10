package com.crystalhelper;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Simple JSON config stored in config/crystalhelper.json. */
public class CrystalConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static CrystalConfig instance = new CrystalConfig();

    /** Cooldown bar, crystal count and "crystal targeted" label near the crosshair. */
    public boolean hud = true;
    /** Hides the big explosion particles so you can see the next block/target faster. */
    public boolean cleanExplosions = true;
    /** Short sound + green hit marker when you hit an end crystal. */
    public boolean hitFeedback = true;

    public static CrystalConfig get() {
        return instance;
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("crystalhelper.json");
    }

    public static void load() {
        Path f = file();
        if (Files.exists(f)) {
            try {
                CrystalConfig loaded = GSON.fromJson(Files.readString(f), CrystalConfig.class);
                if (loaded != null) {
                    instance = loaded;
                }
            } catch (Exception e) {
                CrystalHelperClient.LOGGER.warn("Could not read config, using defaults", e);
            }
        }
        save();
    }

    public static void save() {
        try {
            Files.writeString(file(), GSON.toJson(instance));
        } catch (IOException e) {
            CrystalHelperClient.LOGGER.warn("Could not save config", e);
        }
    }
}
