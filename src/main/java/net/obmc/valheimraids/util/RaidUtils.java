package net.obmc.valheimraids.util;

import org.bukkit.Material;
import org.bukkit.Tag;

public class RaidUtils {

    private static boolean isSolid(Material mat) {
        return mat.isSolid() && !mat.isAir() && !Tag.LEAVES.isTagged(mat);
    }

    private static boolean isAir(Material mat) {
        return mat == Material.AIR || mat == Material.CAVE_AIR || mat == Material.VOID_AIR;
    }

    private static boolean isSpawnableSurface(Material mat) {
        return isSolid(mat) && !Tag.UNSTABLE_BOTTOM_CENTER.isTagged(mat);
    }
}
