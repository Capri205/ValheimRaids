package net.obmc.valheimraids.triggers;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.NamespacedKey;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.obmc.valheimraids.ValheimRaids;
import net.obmc.valheimraids.config.RaidEventConfig;

public class RaidTriggerFactory {

    static Logger log = LoggerFactory.getLogger(ValheimRaids.class);

    private final ValheimRaids plugin;

    public RaidTriggerFactory() {
        plugin = ValheimRaids.getInstance();
    }

    public List<RaidTrigger> buildTriggers(RaidEventConfig config) {
        List<RaidTrigger> triggers = new ArrayList<>();

        for (String trigger : config.getTriggers()) {
            if (trigger.startsWith("advancement:")) {
                String key = trigger.substring("advancement:".length());
                NamespacedKey nsKey = NamespacedKey.fromString(key);
                triggers.add(new AdvancementTrigger(nsKey));
            } else if (trigger.startsWith("biome:")) {
                String key = trigger.substring("biome:".length());
                NamespacedKey biomeKey = NamespacedKey.fromString(key);
                triggers.add(new BiomeProximityTrigger(biomeKey));
            }
        }
        return triggers;
    }
}

