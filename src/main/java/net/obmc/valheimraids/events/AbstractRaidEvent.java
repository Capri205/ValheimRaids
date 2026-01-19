package net.obmc.valheimraids.events;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.entity.Player;

import net.obmc.valheimraids.ValheimRaids;
import net.obmc.valheimraids.config.RaidEventConfig;
import net.obmc.valheimraids.triggers.CompoundTrigger;
import net.obmc.valheimraids.triggers.TriggerContext;

public abstract class AbstractRaidEvent implements RaidEvent {

    protected final ValheimRaids plugin;

    protected final Player targetPlayer;
    protected final String id;
    protected final String name;
    protected final RaidEventConfig config;
    protected final CompoundTrigger trigger;
    protected final RaidEventManager eventManager;
    protected final Set<UUID> activeMobs = ConcurrentHashMap.newKeySet();
    protected boolean running = false;

    public AbstractRaidEvent(Player player, String name, CompoundTrigger trigger, RaidEventConfig config, RaidEventManager eventManager, ValheimRaids plugin) {
        this.targetPlayer = player;
        this.name = name;
        this.id = name.toLowerCase().replace(" ", "_") + "_" + player.getUniqueId();
        this.trigger = trigger;
        this.config = config;
        this.eventManager = eventManager;
        this.plugin = plugin;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public boolean canTrigger(TriggerContext ctx) {
        return !running && trigger.isTriggered(ctx);
    }

    @Override
    public void start() {
        running = true;
    }

    @Override
    public boolean isTracked(UUID mobId) {
        return activeMobs.contains(mobId);
    }

    @Override
    public boolean isRunning() {
        return running;
    }
    @Override
    public void onMobDeath(UUID mobId, UUID playerId) {
        activeMobs.remove(mobId);
    }

    @Override
    public Player getTargetPlayer() {
        return targetPlayer;
    }

    public Set<UUID> getActiveMobs() {
        return activeMobs;
    }

    public boolean isComplete() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'isComplete'");
    }
}

