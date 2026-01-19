package net.obmc.valheimraids.events;

import org.bukkit.entity.Entity;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class RaidMobDespawnEvent extends Event {
    private static final HandlerList handlers = new HandlerList();
    private final Entity entity;
    private final RaidEvent raid;

    public RaidMobDespawnEvent(Entity entity, RaidEvent raid) {
        this.entity = entity;
        this.raid = raid;
    }

    public Entity getEntity() { return entity; }
    public RaidEvent getRaid() { return raid; }

    @Override public HandlerList getHandlers() { return handlers; }
    public static HandlerList getHandlerList() { return handlers; }
}

