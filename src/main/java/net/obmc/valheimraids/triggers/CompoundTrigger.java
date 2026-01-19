package net.obmc.valheimraids.triggers;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.obmc.valheimraids.ValheimRaids;
import net.obmc.valheimraids.config.PluginConfig;

public class CompoundTrigger implements RaidTrigger {

    static Logger log = LoggerFactory.getLogger(ValheimRaids.class);

    private final List<RaidTrigger> triggers;
    private final PluginConfig pluginConfig;

    public CompoundTrigger(List<RaidTrigger> triggers, PluginConfig pluginConfig) {
        this.triggers = triggers;
        this.pluginConfig = pluginConfig;
    }

    public boolean isTriggered(TriggerContext ctx) {

        // static checks
        if (!StaticGuardTrigger.passes(ctx.getPlayer(), pluginConfig)) {
            return false;
        }

        // group triggers by type
        Map<TriggerType, List<RaidTrigger>> grouped = triggers.stream()
            .collect(Collectors.groupingBy(RaidTrigger::getType));

        // AND logic for advancement trigger
        for (RaidTrigger trigger : grouped.getOrDefault(TriggerType.ADVANCEMENT, List.of())) {
if (!trigger.isTriggered(ctx)) {
    log.info("debug - failed advancement");
} else {
    log.info("debug - passed advancement");
}
            if (!trigger.isTriggered(ctx)) return false;
        }

        // OR logic for biome trigger
        boolean biomePassed = grouped
            .getOrDefault(TriggerType.BIOME, List.of())
            .stream()
            .anyMatch(trigger -> trigger.isTriggered(ctx));
if (biomePassed) {
    log.info("debug - biome passed");
} else {
    log.info("debug - biome failed");
}
        return biomePassed;
    }

    @Override
    public String getKey() {
        return null;
    }

    @Override
    public TriggerType getType() {
        return null;
    }
}
