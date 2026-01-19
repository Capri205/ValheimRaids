package net.obmc.valheimraids.util;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;

public class LocationUtils {

    public static boolean findSafeSpawnLocation(Location spawnLoc) {
        World world = spawnLoc.getWorld();
        int x = spawnLoc.getBlockX();
        int z = spawnLoc.getBlockZ();

        int surfaceY = world.getHighestBlockYAt(x, z);
        int scanDepth = 6;
        for (int y = surfaceY; y > surfaceY - scanDepth; y--) {
            Block ground = world.getBlockAt(x, y, z);
            Block spawn = ground.getRelative(BlockFace.UP);
            Block headroom = spawn.getRelative(BlockFace.UP);

            if (isSafeGround(ground) &&
                isAirOrPassable(spawn) &&
                isAirOrPassable(headroom) &&
                hasSkyAccess(spawn)) {

                spawnLoc.setX(x + 0.5);
                spawnLoc.setY(y + 1);
                spawnLoc.setZ(z + 0.5);

                return true;
            }
        }

        return false;
    }

    private static boolean isSafeGround(Block block) {
        Material type = block.getType();
        return type.isSolid() &&
           type != Material.WATER &&
           type != Material.LAVA &&
           type != Material.GLASS &&
           type != Material.ICE &&
           !type.name().contains("LEAVES") &&
           !type.name().contains("SNOW") &&
           !type.name().contains("BUSH") &&
           !type.name().contains("CARPET") &&
           !type.name().contains("LOG") &&
           !type.name().contains("WOOD") &&
           !type.name().contains("FUNGUS") &&
           !type.name().contains("NYLIUM");
    }

    private static boolean isAirOrPassable(Block block) {
       Material type = block.getType();
        return type == Material.AIR || block.isPassable();
    }

    private static boolean hasSkyAccess(Block block) {
        return block.getLightFromSky() > 0;
    }
}
