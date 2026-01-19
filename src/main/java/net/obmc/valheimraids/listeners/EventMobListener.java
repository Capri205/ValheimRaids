package net.obmc.valheimraids.listeners;

import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.type.Door;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityCombustEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.Vector;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.papermc.paper.event.entity.EntityMoveEvent;
import net.obmc.valheimraids.ValheimRaids;
import net.obmc.valheimraids.config.RaidEventConfig;
import net.obmc.valheimraids.events.RaidEvent;
import net.obmc.valheimraids.events.RaidEventManager;
import net.obmc.valheimraids.events.RaidMobDespawnEvent;
import net.obmc.valheimraids.mobs.DoorAttackManager;

public class EventMobListener implements Listener {

    static Logger log = LoggerFactory.getLogger(ValheimRaids.class);

    private final ValheimRaids plugin;
    private final RaidEventManager eventManager;
    private final RaidEventConfig raidConfig;
    private final DoorAttackManager doorAttackManager;

    private static final Set<EntityType> DAYLIGHT_BURNERS = EnumSet.of(
        EntityType.ZOMBIE,
        EntityType.SKELETON,
        EntityType.STRAY,
        EntityType.DROWNED,
        EntityType.ZOMBIE_VILLAGER,
        EntityType.PHANTOM
    );

    public EventMobListener(RaidEventManager eventManager, RaidEventConfig raidConfig, ValheimRaids plugin) {
        this.eventManager = eventManager;
        this.raidConfig = raidConfig;
        this.plugin = plugin;
        this.doorAttackManager = new DoorAttackManager(raidConfig);
    }

    @EventHandler
    public void onMobDeath(EntityDeathEvent event) {
        LivingEntity entity = event.getEntity();
        RaidEvent raidEvent = eventManager.getEventForMob(entity.getUniqueId());
        if (raidEvent == null) return;
        if (raidEvent.isTracked(entity.getUniqueId())) {
            UUID killerId = entity.getKiller() != null ? entity.getKiller().getUniqueId() : null;
            raidEvent.onMobDeath(entity.getUniqueId(), killerId);
        }
    }

    @EventHandler
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof LivingEntity damager)) return;
        if (!(event.getEntity() instanceof Player)) return;
        RaidEvent raidEvent = eventManager.getEventForMob(damager.getUniqueId());
        if (raidEvent == null) return;
        if (raidEvent.isTracked(damager.getUniqueId())) {
            double damage = raidEvent.getMobDamageValue(damager.getUniqueId());
            event.setDamage(damage);
        }
    }

    @EventHandler
    public void onMobDespawned(RaidMobDespawnEvent event) {
        RaidEvent raidEvent = eventManager.getEventForMob(event.getEntity().getUniqueId());
        raidEvent.onMobDeath(event.getEntity().getUniqueId(), null);
    }

    @EventHandler
    public void onCombust(EntityCombustEvent event) {
        Entity entity = event.getEntity();
        if (!eventManager.isRaidMob(entity.getUniqueId())) return;
        if (DAYLIGHT_BURNERS.contains(entity.getType())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onMobMove(EntityMoveEvent event) {
        Entity entity = event.getEntity();
        if (!eventManager.isRaidMob(entity.getUniqueId())) return;

        // get the target
        NamespacedKey key = new NamespacedKey(plugin, "targetPlayer");
        PersistentDataContainer data = entity.getPersistentDataContainer();
        String targetUUIDString = data.get(key, PersistentDataType.STRING);
        if (targetUUIDString == null ) return;
        UUID targetUUID = UUID.fromString(targetUUIDString);
        
        // get block in front of mob
        Block blockInFront = entity.getLocation().getBlock().getRelative(entity.getFacing());
        if (!Tag.DOORS.isTagged(blockInFront.getType())) {
            return;
        }

        Door door = (Door)blockInFront.getBlockData();
        BlockFace facing = door.getFacing();
        Location mobLoc = entity.getLocation();
        Location targetLoc = Bukkit.getPlayer(targetUUID).getLocation();
        Vector doorDir = facing.getDirection();
        Vector mobToPlayer = targetLoc.toVector().subtract(mobLoc.toVector());
        double dot = mobToPlayer.normalize().dot(doorDir);
        if (dot > 0.7 && !door.isOpen()) {
            doorAttackManager.setBreakingDoor(entity.getUniqueId(), true);
            doorAttackManager.tryHit(entity, blockInFront);
        }
    }
}