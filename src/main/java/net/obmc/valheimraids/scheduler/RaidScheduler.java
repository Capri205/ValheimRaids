package net.obmc.valheimraids.scheduler;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.obmc.valheimraids.ValheimRaids;
import net.obmc.valheimraids.config.PluginConfig;
import net.obmc.valheimraids.events.RaidEvent;
import net.obmc.valheimraids.events.RaidEventFactory;
import net.obmc.valheimraids.events.RaidEventManager;
import net.obmc.valheimraids.triggers.StaticGuardTrigger;
import net.obmc.valheimraids.triggers.TriggerContext;

public class RaidScheduler {

    static Logger log = LoggerFactory.getLogger(ValheimRaids.class);

    private final ValheimRaids plugin;
    private final PluginConfig pluginConfig;
    private final Map<String, RaidEventFactory> eventFactories;
    private final RaidEventManager eventManager;

//private boolean doOnce = false;

    public RaidScheduler(ValheimRaids plugin, PluginConfig pluginConfig, Map<String, RaidEventFactory> eventFactories, RaidEventManager eventManager) {
        this.plugin = plugin;
        this.pluginConfig = pluginConfig;
        this.eventFactories = eventFactories;
        this.eventManager = eventManager;
    }

    public void start() {

        long intervalTicks = pluginConfig.getRaidCheckInterval() * 20;

        Bukkit.getScheduler().runTaskTimer(plugin, () -> {

            // get list of players eligible for a raid
            List<Player> onlinePlayers = Bukkit.getOnlinePlayers().stream()
                .filter(Player::isOnline)
                .filter(p -> !eventManager.isPlayerEventRunning(p.getUniqueId()))
                .filter(p -> StaticGuardTrigger.passes(p, pluginConfig))
                .collect(Collectors.toList());
            if (onlinePlayers.isEmpty()) return;

            // choose random player
            Player targetPlayer = onlinePlayers.get(ThreadLocalRandom.current().nextInt(onlinePlayers.size()));

            // build event context
            TriggerContext ctx = new TriggerContext.Builder()
                .player(targetPlayer)
                .build();

            // choose event from eligible events
            List<RaidEvent> eligibleEvents = eventFactories.values().stream()
                .map(factory -> factory.create(targetPlayer))
                .filter(event -> event.canTrigger(ctx))
                .filter(event -> !eventManager.isOnCooldown(event))
                .collect(Collectors.toList());
            if (eligibleEvents.isEmpty()) return;
            if (ThreadLocalRandom.current().nextDouble() > pluginConfig.getRaidTriggerChance()) {
log.info("debug - not 20% chance");
                return;
            }
log.info("debug - 20% chance!");
            // start the event
            RaidEvent chosenEvent = eligibleEvents.get(ThreadLocalRandom.current().nextInt(eligibleEvents.size()));
            chosenEvent.start();
            eventManager.registerPlayerEvent(targetPlayer.getUniqueId(), chosenEvent);

        }, 200, 400);
    }

    public void stop() {
    }
}

