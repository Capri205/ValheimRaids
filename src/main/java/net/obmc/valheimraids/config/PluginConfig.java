package net.obmc.valheimraids.config;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;

import org.bukkit.configuration.file.FileConfiguration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.obmc.valheimraids.ValheimRaids;

public class PluginConfig {

    static Logger log = LoggerFactory.getLogger(ValheimRaids.class);

    protected final ValheimRaids plugin;

    private final FileConfiguration config;

    public final int raidCheckInterval;
    public final double raidTriggerChance;
    public final boolean debugEnabled;
    public final boolean requireSurvivalMode;
    public final boolean disallowVehicles;
    public final boolean disallowSwimming;
    public final boolean disallowFlying;

    public PluginConfig(ValheimRaids plugin) {
        this.plugin = plugin;
        plugin.saveDefaultConfig();
        extractDefaultEvents();
        this.config = plugin.getConfig();

        this.raidCheckInterval = config.getInt("raidCheckInterval", (40*60));
        this.raidTriggerChance = config.getDouble("raidTriggerChance", 0.2);
        this.debugEnabled = config.getBoolean("debugEnabled", false);

        this.requireSurvivalMode = config.getBoolean("requireSurvivalMode", true);
        this.disallowVehicles = config.getBoolean("disallowVehicles", true);
        this.disallowSwimming = config.getBoolean("disallowSwimming", true);
        this.disallowFlying = config.getBoolean("disallowFlying", true);
    }

    private void extractDefaultEvents() {
        File eventsDir = new File(plugin.getDataFolder(), "events");
        if (!eventsDir.exists()) {
            eventsDir.mkdirs();
        }

        String[] defaultEvents = { "forest_is_moving.yml", "you_are_being_hunted.yml" };
        for (String filename : defaultEvents) {
            File outFile = new File(eventsDir, filename);
            if (!outFile.exists()) {
                try (InputStream in = plugin.getResource("events/" + filename)) {
                    if (in != null) {
                        Files.copy(in, outFile.toPath());
                        log.info("Deployed default event: " + filename);
                    } else {
                        log.warn("Missing resource: events/" + filename);
                    }
                } catch (IOException e) {
                    log.warn("Failed to deploy " + filename + ": " + e.getMessage());
                }
            }
        }
    }

    public boolean getBoolean(String key) {
        if (config == null) return false;
        return config.getBoolean(key, false);
    }

    public int getRaidCheckInterval() {
        return this.raidCheckInterval;
    }

    public double getRaidTriggerChance() {
        return this.raidTriggerChance;
    }

    public boolean getRequireSurvuval() {
        return this.requireSurvivalMode;
    }

    public boolean getDisallowVehicles() {
        return this.disallowVehicles;
    }

    public boolean getDisallowSwimming() {
        return this.disallowSwimming;
    }

    public boolean getDisallowFlying() {
        return this.disallowFlying;
    }
}
