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
    public int chargeTicks = 20;
    public int releaseDelayTicks = 3;
    public boolean onlyWhenTargetingMob = false;
    public boolean playSoundWarning = true;
    public boolean showHud = true;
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
