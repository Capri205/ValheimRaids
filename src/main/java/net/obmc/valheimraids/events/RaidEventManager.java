package net.obmc.valheimraids.events;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.obmc.valheimraids.ValheimRaids;

public class RaidEventManager {

    static Logger log = LoggerFactory.getLogger(ValheimRaids.class);

    private final Map<UUID, RaidEvent> playerEvents = new ConcurrentHashMap<>();
    private final Map<UUID, RaidEvent> eventMobs = new ConcurrentHashMap<>();
    private final Map<String, Long> lastTriggerTime = new HashMap<>();

    public void registerPlayerEvent(UUID playerId, RaidEvent event) {
        playerEvents.put(playerId, event);
        markTriggered(event.getName());
    }

    public RaidEvent getEventForPlayer(UUID playerId) {
        return playerEvents.get(playerId);
    }

    public boolean isPlayerEventRunning(UUID playerId) {
        return playerEvents.containsKey(playerId);
    }

    public void unregisterPlayerEvent(UUID playerId) {
        playerEvents.remove(playerId);
    }

    public void trackMob(UUID mobId, RaidEvent event) {
        eventMobs.put(mobId, event);
    }

    public RaidEvent getEventForMob(UUID mobId) {
        return eventMobs.get(mobId);
    }

    public boolean isRaidMob(UUID mobId) {
        return eventMobs.containsKey(mobId);
    }

    public void untrackMob(UUID mobId) {
        eventMobs.remove(mobId);
    }

    public void clearAllEvents() {
        playerEvents.clear();
        eventMobs.clear();
    }

    public void markTriggered(String eventName) {
        lastTriggerTime.put(eventName, System.currentTimeMillis());
    }

    public boolean isOnCooldown(RaidEvent event) {
       long now = System.currentTimeMillis();
        long last = lastTriggerTime.getOrDefault(event.getName(), 0L);
        long cooldownMillis = ((event.getConfig().getCooldownSeconds()) * 20) * 50L;
if ((now - last) < cooldownMillis) {
    log.info("debug - event on cooldown!" + (now-last) + " / " + cooldownMillis);
} else {
    log.info("debug - event not on cooldown");
}
        return (now - last) < cooldownMillis;
    }
}
