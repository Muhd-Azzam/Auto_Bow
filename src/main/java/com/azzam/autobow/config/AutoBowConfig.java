package com.azzam.autobow.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class AutoBowConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File CONFIG_FILE = FabricLoader.getInstance().getConfigDir().resolve("autobow.json").toFile();

    private static AutoBowConfig INSTANCE;

    // Configuration Fields
    public boolean enabled = false;
    public int durabilityThreshold = 10;
    public boolean autoSwitchBow = true;
    public BowSwitchPreference switchPreference = BowSwitchPreference.ANY;
    public int mobDetectionRange = 24; // Blocks (4 to 64)
    public boolean compensateTrajectory = true; // Auto-adjust pitch for arrow gravity drop
    public int chargeTicks = 20;
    public int releaseDelayTicks = 3;
    public boolean onlyWhenTargetingMob = false;
    public boolean workInMenus = true; // Continue firing while in inventory, chests, or menus
    public boolean playSoundWarning = true;
    public boolean showHud = true;
    public HudPosition hudPosition = HudPosition.TOP_LEFT;
    public int hudX = 10;
    public int hudY = 10;

    public static AutoBowConfig getInstance() {
        if (INSTANCE == null) {
            INSTANCE = load();
        }
        return INSTANCE;
    }

    public static AutoBowConfig load() {
        if (CONFIG_FILE.exists()) {
            try (FileReader reader = new FileReader(CONFIG_FILE)) {
                AutoBowConfig config = GSON.fromJson(reader, AutoBowConfig.class);
                if (config != null) {
                    if (config.switchPreference == null) {
                        config.switchPreference = BowSwitchPreference.ANY;
                    }
                    if (config.hudPosition == null) {
                        config.hudPosition = HudPosition.TOP_LEFT;
                    }
                    if (config.mobDetectionRange <= 0) {
                        config.mobDetectionRange = 24;
                    }
                    return config;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        AutoBowConfig newConfig = new AutoBowConfig();
        newConfig.save();
        return newConfig;
    }

    public void save() {
        try {
            if (!CONFIG_FILE.getParentFile().exists()) {
                CONFIG_FILE.getParentFile().mkdirs();
            }
            try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
                GSON.toJson(this, writer);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
