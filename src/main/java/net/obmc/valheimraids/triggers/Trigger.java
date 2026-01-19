package net.obmc.valheimraids.triggers;

import org.bukkit.entity.Player;

public interface Trigger {
    boolean test(Player player);
}
