package net.obmc.valheimraids.events;

import java.util.Set;
import java.util.UUID;

import org.bukkit.entity.Player;

import net.obmc.valheimraids.config.RaidEventConfig;
import net.obmc.valheimraids.triggers.TriggerContext;

public interface RaidEvent {
    String getId();
    String getName();
    Player getTargetPlayer();
    boolean canTrigger(TriggerContext ctx);
    boolean isRunning();
    void start();
    void end();
    boolean isComplete();
    void onMobDeath(UUID mobId, UUID playerId);
    boolean isTracked(UUID mobId);
    public Set<UUID> getActiveMobs();
    RaidEventConfig getConfig();
    public void setCurrentWaveTier(int mobTier);
    double getMobDamageValue(UUID uniqueId);
}