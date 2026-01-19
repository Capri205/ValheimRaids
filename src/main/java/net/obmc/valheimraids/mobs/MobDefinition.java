package net.obmc.valheimraids.mobs;

import java.util.List;

import org.bukkit.entity.EntityType;
import org.bukkit.potion.PotionEffect;

import net.obmc.valheimraids.util.MobUtils;

public class MobDefinition {
    private final String type;
    private final String entityType;
    private final int tier;
    private final String healthRange;
    private final String speedRange;
    private final String damageRange;
    private double healthScaleMin = 1.0;
    private double healthScaleMax = 1.0;
    private double speedScaleMin = 1.0;
    private double speedScaleMax = 1.0;
    private double damageRangeMin = 1.0;
    private double damageRangeMax = 1.0;

    private final String name;
    private final List<PotionEffect> effects;
    private final String overrideClass;

    public MobDefinition(String type, String entityType, String name, int tier, String healthRange, String speedRange, String damageRange, List<PotionEffect> effects, String overrideClass) {
        this.type = type;
        this.entityType = entityType;
        this.tier = tier;
        this.healthRange = healthRange;
        this.speedRange = speedRange;
        this.damageRange = damageRange;
        this.name = name;
        this.effects = effects;
        this.overrideClass = overrideClass;

        double[] healthScale = MobUtils.parseRange(healthRange, 1.0, 1.0);
        this.healthScaleMin = healthScale[0];
        this.healthScaleMax = healthScale[1];

        double[] speedScale = MobUtils.parseRange(speedRange, 1.0, 1.0);
        this.speedScaleMin = speedScale[0];
        this.speedScaleMax = speedScale[1];

        double[] damageRanges = MobUtils.parseRange(damageRange, 1.0, 1.0);
        this.damageRangeMin = damageRanges[0];
        this.damageRangeMax = damageRanges[1];
    }

    public boolean hasOverride() {
        return overrideClass != null && !overrideClass.isEmpty();
    }

    public EntityType getEntityType() {
        return EntityType.valueOf(entityType.toUpperCase());
    }

    public int getTier() {
        return tier;
    }

    public String getName() {
        return name;
    }

    public List<PotionEffect> getEffects() {
        return effects;
    }

    public double getHealthScaleMin() {
        return healthScaleMin;
    }
    public double getHealthScaleMax() {
        return healthScaleMax;
    }

    public double getSpeedScaleMin() {
        return speedScaleMin;
    }
    public double getSpeedScaleMax() {
        return speedScaleMax;
    }

    public double getDamageRangeMin() {
        return damageRangeMin;
    }
    public double getDamageRangeMax() {
        return damageRangeMax;
    }
}
