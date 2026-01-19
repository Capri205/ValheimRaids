package net.obmc.valheimraids.mobs;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.obmc.valheimraids.ValheimRaids;
import net.obmc.valheimraids.util.LocationUtils;
import net.obmc.valheimraids.util.MobUtils;

public class MobFactory {

    static Logger log = LoggerFactory.getLogger(ValheimRaids.class);

    // TODO: move to config
    private static final Map<EntityType, Integer> DETECTION_RANGE_MAP = Map.of(
        EntityType.ZOMBIE, 20,
        EntityType.SKELETON, 16,
        EntityType.CREEPER, 16,
        EntityType.SPIDER, 16,
        EntityType.ENDERMAN, 64,
        EntityType.WITCH, 12,
        EntityType.HUSK, 20,
        EntityType.DROWNED, 20
    );

    public static UUID spawnMob(MobDefinition def, Player player, Plugin plugin) {
        EntityType entityType = def.getEntityType();
        int detectionRange = (int) (DETECTION_RANGE_MAP.getOrDefault(entityType, 16) * 0.8);
        double minRadius = detectionRange * 0.5;
        double maxRadius = detectionRange;

        double angle = ThreadLocalRandom.current().nextDouble(0, 2 * Math.PI);
        double radius = ThreadLocalRandom.current().nextDouble(minRadius, maxRadius);

        double xOffset = Math.cos(angle) * radius;
        double zOffset = Math.sin(angle) * radius;
        Location spawnLoc = player.getLocation().clone().add(xOffset, 0, zOffset);

        int maxAttempts = 10;
        boolean validLocation = false;
        int attempts = 0;
        while(!validLocation && attempts < maxAttempts) {
            attempts++;
            angle = ThreadLocalRandom.current().nextDouble(0, 2 * Math.PI);
            radius = ThreadLocalRandom.current().nextDouble(minRadius, maxRadius);

            xOffset = Math.cos(angle) * radius;
            zOffset = Math.sin(angle) * radius;

            spawnLoc = player.getLocation().clone().add(xOffset, 0, zOffset);

            validLocation = LocationUtils.findSafeSpawnLocation(spawnLoc);
        }
        if (!validLocation) {
            log.warn("Failed to find a suitable spawn after 10 tries. spawing at player");
            spawnLoc = player.getLocation().clone();
//TODO: skip or spawn at player?
        }

        LivingEntity entity = (LivingEntity) player.getWorld().spawnEntity(spawnLoc, entityType);
        MobUtils.sanitize(entity);

        double baseHealth = entity.getAttribute(Attribute.MAX_HEALTH).getBaseValue();
        double healthScaler = MobUtils.randomBetween(def.getHealthScaleMin(), def.getHealthScaleMax());
        double scaledHealth =  healthScaler * baseHealth;
        entity.getAttribute(Attribute.MAX_HEALTH).setBaseValue(scaledHealth);
        entity.setHealth(scaledHealth);

        double baseSpeed = entity.getAttribute(Attribute.MOVEMENT_SPEED).getBaseValue();
        double speedScaler = MobUtils.randomBetween(def.getSpeedScaleMin(), def.getSpeedScaleMax());
        double scaledSpeed =  speedScaler * baseSpeed;
        entity.getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(scaledSpeed);
        entity.setFireTicks(-1);

        if (def.getName() != null) {
            entity.setCustomName(def.getName() + "(" + def.getTier() + "," + String.format("%.2f", scaledHealth) + "," + String.format("%.2f", scaledSpeed) + ")");
            entity.setCustomNameVisible(true);
        }

        for (PotionEffect effect : def.getEffects()) {
            entity.addPotionEffect(effect);
        }

        if (entity instanceof Mob) {
            ((Mob) entity).setTarget(player);
            entity.getPersistentDataContainer().set(
                new NamespacedKey(plugin, "targetPlayer"),
                PersistentDataType.STRING,
                player.getUniqueId().toString()
            );
        }

        entity.getPersistentDataContainer().set(
            new NamespacedKey(plugin, "spawnTime"),
            PersistentDataType.LONG,
            System.currentTimeMillis()
        );
        double damageModifier = MobUtils.randomBetween(def.getDamageRangeMin(), def.getDamageRangeMax());

        entity.getPersistentDataContainer().set(
            new NamespacedKey(plugin, "damageModifier"),
            PersistentDataType.DOUBLE,
            damageModifier
        );
        return entity.getUniqueId();
    }
}
