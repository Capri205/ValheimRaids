package net.obmc.valheimraids;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.bukkit.configuration.file.YamlConfiguration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.papermc.paper.plugin.loader.PluginClasspathBuilder;
import io.papermc.paper.plugin.loader.PluginLoader;
import net.obmc.valheimraids.config.PluginConfig;
import net.obmc.valheimraids.config.RaidEventConfig;
import net.obmc.valheimraids.events.ForestIsMovingEvent;
import net.obmc.valheimraids.events.RaidEventFactory;
import net.obmc.valheimraids.events.RaidEventManager;
import net.obmc.valheimraids.scheduler.RaidScheduler;
import net.obmc.valheimraids.triggers.CompoundTrigger;
import net.obmc.valheimraids.triggers.RaidTrigger;
import net.obmc.valheimraids.triggers.RaidTriggerFactory;

public class ValheimRaidsLoader implements PluginLoader {

    static Logger log = LoggerFactory.getLogger(ValheimRaids.class);

    private ValheimRaids plugin = ValheimRaids.getInstance();

    private PluginConfig pluginConfig;

    public ValheimRaidsLoader() {
        this.plugin = ValheimRaids.getInstance();
    }

    @Override
    public void classloader(PluginClasspathBuilder classpathBuilder) {
        //throw new UnsupportedOperationException("Unimplemented method 'classloader'");
    }

    public void enable() {
        this.pluginConfig = new PluginConfig(plugin);
        RaidEventManager eventManager = new RaidEventManager();
        Map<String, RaidEventFactory> eventFactories = loadEvents(eventManager);
        RaidScheduler raidScheduler = new RaidScheduler(plugin, pluginConfig, eventFactories, eventManager);
        raidScheduler.start();
    }

    public void loadConfiguration() {

        
    }

    public Map<String, RaidEventFactory> loadEvents(RaidEventManager eventManager) {
        Map<String, RaidEventFactory> factories = new HashMap<>();

        File configDir = new File(plugin.getDataFolder(), "events");
        if (!configDir.exists()) configDir.mkdirs();

        for (File file : Objects.requireNonNull(configDir.listFiles((dir, name) -> name.endsWith(".yml")))) {
            YamlConfiguration fileConfig = YamlConfiguration.loadConfiguration(file);
            if (fileConfig.getValues(false).isEmpty()) {
                log.warn("Invalid config file: " + file.getName());
                continue;
            }
            RaidEventConfig config = new RaidEventConfig(fileConfig);
            if (!config.isValid()) {
                log.warn("Invalid config file: " + file.getName());
                continue;
            }
            RaidEventFactory factory = buildFactory(config, eventManager);
            if (factory != null) {
                factories.put(config.getName().toLowerCase(), factory);
                log.info("Loaded event: " + config.getName());
            }
        }

        return factories;
    }

    private RaidEventFactory buildFactory(RaidEventConfig config, RaidEventManager eventManager) {
        String name = config.getName();
        String type = config.getType();

        RaidTriggerFactory triggerFactory = new RaidTriggerFactory();
        List<RaidTrigger> triggers = triggerFactory.buildTriggers(config);
        CompoundTrigger compoundTrigger = new CompoundTrigger(triggers, pluginConfig);

        switch (type.toLowerCase()) {
            case "forest_is_moving":
                return player -> {
                    ForestIsMovingEvent event = new ForestIsMovingEvent(
                        player, name, compoundTrigger, config, eventManager, plugin
                    );
                    return event;
                };
            default:
                log.warn("Unknown event type: " + type + " for event: " + name);
                return null;
        }
    }

    public void loadClasses() {
    }

    public void loadDependencies() {
    }
}
