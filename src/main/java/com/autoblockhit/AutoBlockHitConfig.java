package com.autoblockhit;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class AutoBlockHitConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final File settingsFile;

    private boolean enabled = true;
    private boolean autoBlockAnimation = true;
    private long swingCycleMs = 450;
    private long animationPersistTime = 400;

    public AutoBlockHitConfig(File configDir) {
        this.settingsFile = new File(configDir, "autoblockhit.json");
        load();
    }

    public void load() {
        if (!settingsFile.exists()) return;
        try (Reader reader = new FileReader(settingsFile)) {
            Map<String, Object> data = GSON.fromJson(reader, Map.class);
            if (data == null) return;
            enabled = getBool(data, "enabled", true);
            autoBlockAnimation = getBool(data, "autoBlockAnimation", true);
            swingCycleMs = getLong(data, "swingCycleMs", 450);
            animationPersistTime = getLong(data, "animationPersistTime", 400);
        } catch (Exception e) {
            AutoBlockHitMod.LOGGER.error("Failed to load config", e);
        }
    }

    public void save() {
        try {
            settingsFile.getParentFile().mkdirs();
            try (Writer writer = new FileWriter(settingsFile)) {
                Map<String, Object> data = new HashMap<>();
                data.put("enabled", enabled);
                data.put("autoBlockAnimation", autoBlockAnimation);
                data.put("swingCycleMs", swingCycleMs);
                data.put("animationPersistTime", animationPersistTime);
                GSON.toJson(data, writer);
            }
        } catch (Exception e) {
            AutoBlockHitMod.LOGGER.error("Failed to save config", e);
        }
    }

    private boolean getBool(Map<String, Object> data, String key, boolean def) {
        Object val = data.get(key);
        return val instanceof Boolean ? (Boolean) val : def;
    }

    private long getLong(Map<String, Object> data, String key, long def) {
        Object val = data.get(key);
        return val instanceof Number ? ((Number) val).longValue() : def;
    }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean v) { enabled = v; save(); }

    public boolean isAutoBlockAnimation() { return autoBlockAnimation; }
    public void setAutoBlockAnimation(boolean v) { autoBlockAnimation = v; save(); }

    public long getSwingCycleMs() { return swingCycleMs; }
    public void setSwingCycleMs(long v) { swingCycleMs = v; save(); }

    public long getAnimationPersistTime() { return animationPersistTime; }
    public void setAnimationPersistTime(long v) { animationPersistTime = v; save(); }
}
