package com.arnav.cropsentinel;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

@Environment(EnvType.CLIENT)
public final class CropSentinelConfig {
    public static boolean enabled = true;
    public static int radius = 32;
    public static int scanIntervalTicks = 80;
    public static boolean actionBarNotify = true;
    public static boolean chatNotify = false;
    public static int reminderIntervalSeconds = 60;

    private CropSentinelConfig() {}

    private static Path configFile() {
        return FabricLoader.getInstance().getConfigDir().resolve("cropsentinel.properties");
    }

    public static void load() {
        Path path = configFile();
        if (!Files.exists(path)) return;
        Properties props = new Properties();
        try (Reader r = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            props.load(r);
        } catch (IOException e) {
            System.err.println("[CropSentinel] Failed to load config: " + e.getMessage());
            return;
        }
        enabled                 = bool(props, "enabled", enabled);
        radius                  = clamp(integer(props, "radius", radius), 8, 64);
        scanIntervalTicks       = clamp(integer(props, "scanIntervalTicks", scanIntervalTicks), 20, 400);
        actionBarNotify         = bool(props, "actionBarNotify", actionBarNotify);
        chatNotify              = bool(props, "chatNotify", chatNotify);
        reminderIntervalSeconds = clamp(integer(props, "reminderIntervalSeconds", reminderIntervalSeconds), 0, 600);
    }

    public static void save() {
        Properties props = new Properties();
        props.setProperty("enabled", String.valueOf(enabled));
        props.setProperty("radius", String.valueOf(radius));
        props.setProperty("scanIntervalTicks", String.valueOf(scanIntervalTicks));
        props.setProperty("actionBarNotify", String.valueOf(actionBarNotify));
        props.setProperty("chatNotify", String.valueOf(chatNotify));
        props.setProperty("reminderIntervalSeconds", String.valueOf(reminderIntervalSeconds));
        try {
            Files.createDirectories(configFile().getParent());
            try (Writer w = Files.newBufferedWriter(configFile(), StandardCharsets.UTF_8)) {
                props.store(w, "Crop Sentinel Configuration");
            }
        } catch (IOException e) {
            System.err.println("[CropSentinel] Failed to save config: " + e.getMessage());
        }
    }

    private static boolean bool(Properties p, String key, boolean def) {
        String v = p.getProperty(key);
        return v != null ? Boolean.parseBoolean(v) : def;
    }

    private static int integer(Properties p, String key, int def) {
        String v = p.getProperty(key);
        if (v == null) return def;
        try { return Integer.parseInt(v); } catch (NumberFormatException e) { return def; }
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
