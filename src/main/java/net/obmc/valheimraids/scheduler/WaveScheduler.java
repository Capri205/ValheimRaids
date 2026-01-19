package net.obmc.valheimraids.scheduler;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import org.bukkit.Bukkit;
import org.bukkit.EntityEffect;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.obmc.valheimraids.ValheimRaids;
import net.obmc.valheimraids.config.WaveConfig;
import net.obmc.valheimraids.events.RaidEvent;
import net.obmc.valheimraids.events.RaidEventManager;
import net.obmc.valheimraids.events.RaidMobDespawnEvent;
import net.obmc.valheimraids.events.RaidProgressTracker;
import net.obmc.valheimraids.mobs.MobDefinition;
import net.obmc.valheimraids.mobs.MobFactory;

public class WaveScheduler {

    static Logger log = LoggerFactory.getLogger(ValheimRaids.class);

    private final Plugin plugin;
    private final RaidEvent event;
    private final RaidEventManager eventManager;
    private final RaidProgressTracker raidProgressTracker;
    private final Player player;
    private final List<WaveConfig> waves;
    private final Set<Integer> scheduledTasks = new HashSet<>();
    private int currentWave = 0;
    private boolean running = false;
    private long lastSpawnTime = 0;
    private final Map<UUID, Location> lastPositions = new HashMap<>();
    private final Map<UUID, Long> lastMovedTimes = new HashMap<>();
    private final Map<UUID, Long> lastTargetTime = new HashMap<>();

    public WaveScheduler(Plugin plugin, RaidEvent event, RaidEventManager eventManager, List<WaveConfig> waves, RaidProgressTracker raidProgressTracker) {
        this.plugin = plugin;
        this.event = event;
        this.eventManager = eventManager;
        this.raidProgressTracker = raidProgressTracker;
        this.player = event.getTargetPlayer();
        this.waves = waves;
    }

    public void start() {
        if (running) return;
        running = true;
        scheduleNextWave(0L);
        mobStatusChecker();
    }

    private void scheduleNextWave(long delayTicks) {
        if (currentWave >= waves.size()) {
            running = false;
            return;
        }

        WaveConfig wave = waves.get(currentWave);
        long delay = Math.max(wave.getDelayTicks(), delayTicks);

        int taskId = Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!event.isRunning()) return;
            if (wave.isAdaptiveDelay() && event.getActiveMobs().size() >= wave.getMaxActiveMobs()) {
                scheduleNextWave(140L);
                return;
            }

            spawnWave(wave);
            currentWave++;
            scheduleNextWave(wave.getDelayTicks());
        }, delay).getTaskId();
        scheduledTasks.add(taskId);
    }

    private void spawnWave(WaveConfig wave) {

        List<MobDefinition> pool = event.getConfig().getMobDefinitionsUpToTier(wave.getMobTier());
        if (pool.isEmpty()) {
            return;
        }
        event.setCurrentWaveTier(wave.getMobTier());
        for (int i = 0; i < wave.getCount(); i++) {
            int taskId = Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (!event.isRunning()) return;

                long now = System.currentTimeMillis();
                if (now - lastSpawnTime < 2000) { // throttle: 2 seconds between spawns
                    return;
                }

                if (event.getActiveMobs().size() >= wave.getMaxActiveMobs()) {
                    return;
                }
                lastSpawnTime = now;

                MobDefinition def = pool.get(ThreadLocalRandom.current().nextInt(pool.size()));
                UUID mobId = MobFactory.spawnMob(def, player, plugin);
                raidProgressTracker.recordSpawn();
                eventManager.trackMob(mobId, event);
                event.getActiveMobs().add(mobId);
            }, i * wave.getSpawnCooldownTicks()).getTaskId();

            scheduledTasks.add(taskId);
        }
    }

    public void stop() {
       running = false;
        for (int taskId : scheduledTasks) {
            Bukkit.getScheduler().cancelTask(taskId);
        }
        scheduledTasks.clear();
    }

    private void mobStatusChecker() {
        int cleanupTaskId = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (UUID mobId : event.getActiveMobs()) {
                Entity entity = Bukkit.getEntity(mobId);
                if (!(entity instanceof LivingEntity) || entity.isDead()) continue;

                Mob mob = (Mob) entity;

                boolean farFromPlayer = mob.getLocation().distance(player.getLocation()) > 30;
                if (farFromPlayer) {
                    despawnEntity(entity);
                }

                // retarget mob onto player if necessary
                LivingEntity currentTarget = mob.getTarget();
                boolean lostTarget = currentTarget == null || !currentTarget.getUniqueId().equals(player.getUniqueId());
                if (!lostTarget) {
                    lastTargetTime.put(mob.getUniqueId(), System.currentTimeMillis());
                } else {
                    long last = lastTargetTime.getOrDefault(mob.getUniqueId(), System.currentTimeMillis());
                    long delta = System.currentTimeMillis() - last;
                    // Allow up to 8 seconds of "blind chasing"
                    if (delta < 8000) {
                        mob.setTarget(player);
                    }
                }

                // check mobs over 5 seconds old for idle or stuck and despawn if they are
                Long spawnTime = mob.getPersistentDataContainer().get(
                    new NamespacedKey(plugin, "spawnTime"),
                    PersistentDataType.LONG
                );
                if (spawnTime != null && System.currentTimeMillis() - spawnTime > 5000) {
                    if (isMobIdleOrStuck(mob)) {
                        despawnEntity(entity);
                    }
                }
            }
        }, 100L, 40L).getTaskId();

        scheduledTasks.add(cleanupTaskId);
    }

    private boolean isMobIdleOrStuck(LivingEntity mob) {
        UUID id = mob.getUniqueId();
        Location current = mob.getLocation();
        Location last = lastPositions.get(id);

        // first time seeing this mob
        if (last == null) {
            lastPositions.put(id, current.clone());
            lastMovedTimes.put(id, System.currentTimeMillis());
            return false;
        }

        // check movement
        if (current.distanceSquared(last) > 0.2) { // moved at least ~0.45 blocks
            lastPositions.put(id, current.clone());
            lastMovedTimes.put(id, System.currentTimeMillis());
            return false;
        }

        // hasn't moved — check how long
        long lastMoved = lastMovedTimes.get(id);
        long idleTime = System.currentTimeMillis() - lastMoved;
        return idleTime > 8000; // 8 seconds of no movement
    }

    private void despawnEntity(Entity entity) {
        entity.playEffect(EntityEffect.ENTITY_POOF);
        entity.remove();
        Bukkit.getPluginManager().callEvent(new RaidMobDespawnEvent(entity, event));
    }
}
