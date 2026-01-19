package net.obmc.valheimraids.triggers;

import java.util.Map;
import java.util.function.Predicate;

import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.obmc.valheimraids.ValheimRaids;
import net.obmc.valheimraids.config.PluginConfig;

public class StaticGuardTrigger {

    static Logger log = LoggerFactory.getLogger(ValheimRaids.class);

    static Map<String, Predicate<Player>> guards = Map.of(
        "requireSurvivalMode", p -> p.getGameMode() == GameMode.SURVIVAL,
        "disallowVehicles", p -> !p.isInsideVehicle(),
        "disallowSwimming", p ->  p.isSwimming() || !p.getLocation().getBlock().isLiquid(),
        "disallowFlying", p -> !p.isFlying()
    );

    public static boolean passes(Player player, PluginConfig config) {
        for (Map.Entry<String, Predicate<Player>> entry : guards.entrySet()) {
            String key = entry.getKey();
            Predicate<Player> predicate = entry.getValue();
            boolean configEnabled = config.getBoolean(key);
            boolean playerState = !predicate.test(player); // true if player violates the guard
log.info(String.format("debug - %s - config: %s, is player: %s", key, configEnabled, playerState));
            if (configEnabled && playerState) {
                return false;
            }
        }
        return true;
    }
}
