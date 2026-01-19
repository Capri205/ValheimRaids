package net.obmc.valheimraids.util;

import org.bukkit.entity.Chicken;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Zombie;

public class MobUtils {

    public static void sanitize(Entity entity) {
        if (entity instanceof Zombie zombie) {
            zombie.setBaby(false);
            zombie.setShouldBurnInDay(false);
            zombie.setCanPickupItems(false);
            zombie.getEquipment().clear();
            zombie.setRemoveWhenFarAway(false);
            zombie.setGlowing(true);
            zombie.setCanPickupItems(false);
            // Check if it's a zombie riding a chicken
            if (entity instanceof Zombie && entity.isInsideVehicle()) {
                Entity vehicle = ((Zombie) entity).getVehicle();
                if (vehicle instanceof Chicken) {
                    entity.leaveVehicle();
                    vehicle.remove();
                }
            }
        }
    }

    public static double randomBetween(double min, double max) {
        if (min > max) {
            double temp = min;
            min = max;
            max = temp;
        }
        return min + (Math.random() * (max - min));
    }

    public static double[] parseRange(String range, double defaultMin, double defaultMax) {
        if (range == null || range.trim().isEmpty()) {
            return new double[] { defaultMin, defaultMax };
        }

        String normalized = range.replace("–", "-").trim();
        String[] parts = normalized.split("-");
        try {
            if (parts.length == 2) {
                double min = Math.max(0.0, Double.parseDouble(parts[0].trim()));
                double max = Math.max(min, Double.parseDouble(parts[1].trim()));
                return new double[] { min, max };
            } else if (parts.length == 1) {
                double value = Math.max(0.0, Double.parseDouble(parts[0].trim()));
                return new double[] { value, value };
            }
        } catch (NumberFormatException ignored) {}

        return new double[] { defaultMin, defaultMax };
    }
}
