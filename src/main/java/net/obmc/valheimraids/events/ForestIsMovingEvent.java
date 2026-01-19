package net.obmc.valheimraids.events;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import org.bukkit.Bukkit;
import org.bukkit.EntityEffect;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.persistence.PersistentDataType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.obmc.valheimraids.ValheimRaids;
import net.obmc.valheimraids.config.RaidEventConfig;
import net.obmc.valheimraids.listeners.EventMobListener;
import net.obmc.valheimraids.mobs.MobDefinition;
import net.obmc.valheimraids.mobs.MobFactory;
import net.obmc.valheimraids.scheduler.WaveScheduler;
import net.obmc.valheimraids.triggers.CompoundTrigger;
import net.obmc.valheimraids.triggers.TriggerContext;

public class ForestIsMovingEvent extends AbstractRaidEvent {

    static Logger log = LoggerFactory.getLogger(ValheimRaids.class);

    private final Listener raidListener;
    private WaveScheduler waveScheduler;
    private RaidProgressTracker raidProgressTracker;
    private RaidRewards raidRewards;
    private int currentWave = 0;
    private int currentWaveTier = 1;

    public ForestIsMovingEvent(Player player, String name, CompoundTrigger trigger, RaidEventConfig config, RaidEventManager eventManager, ValheimRaids plugin) {
        super(player, "Forest Is Moving", trigger, config, eventManager, plugin);
        this.raidProgressTracker = new RaidProgressTracker();
        this.raidRewards = new RaidRewards(player, config, raidProgressTracker);
        this.waveScheduler = new WaveScheduler(plugin, this, eventManager, config.getWaves(), raidProgressTracker);
        this.raidListener = new EventMobListener(eventManager, config, plugin);
    }
 
    public String getName() {
        return config.getName();
    }

    @Override
    public boolean canTrigger(TriggerContext ctx) {
        return trigger.isTriggered(ctx);
    }

    public void start() {

        if (running) return;
        running = true;

        World world = targetPlayer.getWorld();
        Bukkit.broadcastMessage("§2" + config.getName());
        world.playSound(targetPlayer.getLocation(), Sound.ENTITY_EVOKER_PREPARE_ATTACK, 1.0f, 0.6f);

        waveScheduler.start();

        Bukkit.getPluginManager().registerEvents(raidListener, plugin);
        Bukkit.getScheduler().runTaskLater(plugin, this::end, config.getDurationTicks());
    }

    private MobDefinition getRandomMobDefinition() {
        List<MobDefinition> mobs = config.getMobDefinitions();
        return mobs.get(ThreadLocalRandom.current().nextInt(mobs.size()));
    }

    @Override
    public void end() {

        Bukkit.broadcastMessage("§aThe forest rests.");
        targetPlayer.getLocation().getWorld().playSound(targetPlayer.getLocation(), Sound.BLOCK_AMETHYST_BLOCK_BREAK, 1.0f, 0.8f);
        waveScheduler.stop();

        if (config.getEndEventDespawn()) {
            for (UUID uuid : activeMobs) {
                Entity entity = Bukkit.getEntity(uuid);
                if (entity instanceof LivingEntity && entity.isValid()) {
                    entity.playEffect(EntityEffect.ENTITY_POOF);
                    entity.remove();
                }
            }
        }
        activeMobs.clear();
        running = false;
        raidRewards.distributeRewards();
        eventManager.unregisterPlayerEvent(targetPlayer.getUniqueId());
        HandlerList.unregisterAll(raidListener);
    }

    @Override
    public boolean isComplete() {
        boolean allWavesDone = currentWave >= config.getWaves().size();
        boolean noActiveMobs = activeMobs.isEmpty();
        return allWavesDone && noActiveMobs;
    }

    @Override
    public RaidEventConfig getConfig() {
        return config;
    }

    public void setCurrentWaveTier(int tier) {
        this.currentWaveTier = tier;
    }

    public void onMobDeath(UUID mobId, UUID playerId) {
        if (activeMobs.remove(mobId)) {
            if (playerId != null && playerId.equals(targetPlayer.getUniqueId())) {
                raidProgressTracker.recordKill();
            }
            if (running) {
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    List<MobDefinition> pool = config.getMobDefinitionsUpToTier(currentWaveTier);
                    MobDefinition def = pool.get(ThreadLocalRandom.current().nextInt(pool.size()));
                    UUID newMobId = MobFactory.spawnMob(def, targetPlayer, plugin);
                    raidProgressTracker.recordSpawn();
                    eventManager.trackMob(newMobId, this);
                    activeMobs.add(newMobId);
                }, 20L);
            }
        }
    }

    public double getMobDamageValue(UUID uuid) {
        if (activeMobs.contains(uuid)) {
            return Bukkit.getEntity(uuid).getPersistentDataContainer().get(
                new NamespacedKey(plugin, "damageModifier"),
                PersistentDataType.DOUBLE
            );
        }
        return 1.0;
    }
}



