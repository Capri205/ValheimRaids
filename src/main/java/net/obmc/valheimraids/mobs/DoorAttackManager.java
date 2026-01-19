package net.obmc.valheimraids.mobs;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.data.type.Door;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Mob;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.obmc.valheimraids.ValheimRaids;
import net.obmc.valheimraids.config.RaidEventConfig;

public class DoorAttackManager {

    static Logger log = LoggerFactory.getLogger(ValheimRaids.class);

    private final RaidEventConfig config;
    private final Set<UUID> breakingDoor = ConcurrentHashMap.newKeySet();
    private final Map<Location, Double> doorHealth = new HashMap<>();
    private final Map<UUID, Long> lastDoorHit = new HashMap<>();

    public DoorAttackManager(RaidEventConfig config) {
        this.config = config;
    }

    public void setBreakingDoor(UUID mobId, boolean isBreaking) {
        if (isBreaking) {
            breakingDoor.add(mobId);
        } else {
            breakingDoor.remove(mobId);
        }
    }

    public boolean isBreakingDoor(UUID mobId) {
        return breakingDoor.contains(mobId);
    }

    public void tryHit(Entity entity, Block door) {
        if (!(door.getBlockData() instanceof Door)) return;

        // Cooldown check
        long now = System.currentTimeMillis();
        long last = lastDoorHit.getOrDefault(entity.getUniqueId(), 0L);
        long cooldown = config.getDoorHitCooldown();

        if (now - last < cooldown) {
            return;
        }
        lastDoorHit.put(entity.getUniqueId(), now);

        // durability check
        Material type = door.getType();
        double maxDurability = config.getDoorDurability(type);
        double damagePerHit = config.getDoorDamagePerHit();

        Location doorLocation = door.getLocation();
        doorHealth.putIfAbsent(doorLocation, maxDurability);

        double health = doorHealth.get(doorLocation);
        health -= damagePerHit;

        // hit feedback
        Mob mob = (Mob)entity;
        mob.swingMainHand();
        entity.getWorld().playSound(doorLocation, Sound.BLOCK_WOOD_HIT, 1.0f, 1.0f);
        entity.getWorld().spawnParticle(
            Particle.BLOCK_CRUMBLE,
            doorLocation.clone().add(0.5, 1.0, 0.5),
            20, 0.3, 0.3, 0.3, 0.1,
            door.getBlockData()
        );
        entity.getWorld().spawnParticle(Particle.CRIT, doorLocation.clone().add(0.5, 1.0, 0.5), 25);
        if (health <= 0) {
            // break door
            door.setType(Material.AIR);
            doorHealth.remove(doorLocation);
            entity.getWorld().playSound(doorLocation, Sound.BLOCK_WOOD_BREAK, 1.0f, 1.0f);
            entity.getWorld().spawnParticle(
                Particle.BLOCK_CRUMBLE,
                doorLocation.clone().add(0.5, 1.0, 0.5),
                50, 0.5, 0.5, 0.5, 0.2,
                door.getBlockData()
            );
            entity.getWorld().playSound(doorLocation, Sound.BLOCK_CHAIN_BREAK, 1.0f, 1.0f);
            entity.getWorld().spawnParticle(Particle.CRIT, doorLocation.clone().add(0.5, 1.0, 0.5), 50, 0.5, 0.5, 0.5, 0.2);
        }
        doorHealth.put(doorLocation, health);
    }
}
