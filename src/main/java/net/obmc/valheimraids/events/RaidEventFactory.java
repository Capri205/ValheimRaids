package net.obmc.valheimraids.events;

import org.bukkit.entity.Player;

@FunctionalInterface
public interface RaidEventFactory {
    RaidEvent create(Player player);

    default String getName() {
        return "Unnamed event";
    };

    default boolean canTrigger(Player player) {
        return true;
    };
}

