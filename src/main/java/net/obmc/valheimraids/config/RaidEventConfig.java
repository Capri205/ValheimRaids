package net.obmc.valheimraids.config;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.obmc.valheimraids.ValheimRaids;
import net.obmc.valheimraids.mobs.MobDefinition;
import net.obmc.valheimraids.util.ConfigUtils;

public class RaidEventConfig {

    static Logger log = LoggerFactory.getLogger(ValheimRaids.class);

    private YamlConfiguration fileConfig;
    private boolean valid = false;

    private final String eventKey;
    private String eventName;
    private String eventType;
    private int durationSeconds;
    private int cooldownSeconds;
    private boolean endEventDespawn;
    private List<String> triggers;
    private List<MobDefinition> mobDefinitions = new ArrayList<>();
    private List<WaveConfig> waves = new ArrayList<>();
    private boolean doorBreaker;
    private long doorHitCooldownMs;
    private double doorDamagePerHit;
    private double defaultDoorDurability;
    private final Map<Material, Double> doorDurability = new HashMap<>();
    private List<RaidRewardDrop> rewardDrops = new ArrayList<>();
    private int rewardExperienceAmount = 10;
    private boolean scaleWithKillRate = true;
    private double biasBoost = 0.3;
    private double biasMultiplier = 0.7;

    public RaidEventConfig(YamlConfiguration fileConfig) {

        this.fileConfig = fileConfig;
        this.eventKey = fileConfig.getKeys(false).stream().findFirst().orElse(null);
        if (eventKey != null) {
            this.valid = loadConfig();
        }
    }

    private boolean loadConfig() {

        ConfigurationSection mainConfig = fileConfig.getConfigurationSection(eventKey);
        this.eventName = mainConfig.getString("name", "Unnamed Event");
        this.eventType = mainConfig.getString("type", "Unknown Type");
        this.durationSeconds = mainConfig.getInt("durationSeconds", 120);
        this.endEventDespawn = mainConfig.getBoolean("endEventDespawn");
        this.cooldownSeconds = mainConfig.getInt("cooldownSeconds", 3600);

        this.triggers = mainConfig.getStringList("triggers");

        // triggers
        if (!mainConfig.contains("triggers")) {
            log.warn("Event " + this.eventKey + " does not contain a triggers section");
            return false;
        }
        List<String> rawTriggers = mainConfig.getStringList("triggers");
        if (!rawTriggers.isEmpty()) {
            this.triggers = new ArrayList<>(rawTriggers);
        } else {
            this.triggers = Collections.emptyList();
        }

        // mobs
        List<Map<?, ?>> mobList = mainConfig.getMapList("mobs");
        for (Map<?, ?> mobMap : mobList) {
            String type = (String) mobMap.get("type");
            String entityType = (String) mobMap.get("entityType");
            int tier = mobMap.containsKey("tier") ? ((Number) mobMap.get("tier")).intValue() : 1;
            String healthRange = (String) mobMap.getOrDefault("healthRange", null);
            String speedRange = (String) mobMap.getOrDefault("speedRange", null);
            String damageRange = (String) mobMap.getOrDefault("damageRange", null);
            String name = (String) mobMap.getOrDefault("name", null);
            String override = (String) mobMap.getOrDefault("overrideClass", null);

            List<PotionEffect> effects = new ArrayList<>();
            Object rawEffects = mobMap.get("effects");
            List<String> effectStrings = new ArrayList<>();
            if (rawEffects instanceof List<?> list) {
                for (Object obj : list) {
                    if (obj instanceof String string) {
                        effectStrings.add(string);
                    }
                }
            }
            for (String effectStr : effectStrings) {
                String[] parts = effectStr.split(":");
                PotionEffectType typeEnum = PotionEffectType.getByName(parts[0].toUpperCase());
                int level = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;
                if (typeEnum != null) {
                    effects.add(new PotionEffect(typeEnum, Integer.MAX_VALUE, level));
                }
            }

            mobDefinitions.add(new MobDefinition(type, entityType, name, tier, healthRange, speedRange, damageRange, effects, override));
        }

        // waves or just add one
        if (!mainConfig.contains("waves")) {
            waves.add(new WaveConfig(5, 0, 10 , 40, 1, true ));
        } else {
            List<Map<?, ?>> waveList = mainConfig.getMapList("waves");
            for (Map<?, ?> waveMap : waveList) {
                int count = ConfigUtils.getIntSafe(waveMap, "count", 5);
                long delay = ConfigUtils.getLongSafe(waveMap, "delayTicks", 0L);
                int maxActive = ConfigUtils.getIntSafe(waveMap, "maxActiveMobs", 10);
                long cooldown = ConfigUtils.getLongSafe(waveMap, "spawnCooldownTicks", 40L);
                int tier = ConfigUtils.getIntSafe(waveMap, "mobTier", 1);
                boolean adaptive = ConfigUtils.getBooleanSafe(waveMap, "adaptiveDelay", true);
                WaveConfig wave = new WaveConfig(count, delay, maxActive, cooldown, tier, adaptive);
                waves.add(wave);
            }
        }

        // behaviors
        this.doorBreaker = mainConfig.getBoolean("behaviors.doorBreaker", false);
        this.doorHitCooldownMs = mainConfig.getLong("behaviors.doorHitCooldownMs", 2000);
        this.doorDamagePerHit = mainConfig.getDouble("behaviors.doorDamagePerHit", 0.2);
        this.defaultDoorDurability = mainConfig.getDouble("behaviors.defaultDoorDurability", 10);
        ConfigurationSection doorDurabilitysection = mainConfig.getConfigurationSection("behaviors.doorDurability");
        if (doorDurabilitysection != null) {
            for (String key : doorDurabilitysection.getKeys(false)) {
                try {
                    Material mat = Material.valueOf(key);
                    double durability = doorDurabilitysection.getDouble(key, this.defaultDoorDurability);
                    doorDurability.put(mat, durability);
                } catch (IllegalArgumentException e) {
                    log.error("Invalid material in doorDurability: " + key);
                }
            }
        }

        // rewards
        if (!mainConfig.contains("rewards")) {
            this.rewardExperienceAmount = 10;
            rewardDrops.add(new RaidRewardDrop("item", Material.EMERALD, 1));
            rewardDrops.add(new RaidRewardDrop("item", Material.IRON_INGOT, 1));
            this.scaleWithKillRate = true;
            this.biasBoost = 0.3;
            this.biasMultiplier = 0.7;
        } else {
            List<Map<?, ?>> rewardDropList = mainConfig.getMapList("rewards.drops");
            for (Map<?, ?> rewardMap : rewardDropList) {
                String type = rewardMap.get("type").toString();
                Material material = Material.valueOf(rewardMap.get("material").toString());
                int amount = ConfigUtils.getIntSafe(rewardMap, "amount", 1);
                rewardDrops.add(new RaidRewardDrop(type, material, amount));
            }
            if (mainConfig.contains("rewards.experience")) {
                this.rewardExperienceAmount = mainConfig.getInt("rewards.experience.amount", 10);
            }
            if (mainConfig.contains("rewards.scaleWithKillRate")) {
                this.scaleWithKillRate = mainConfig.getBoolean("rewards.scaleWithKillRate", true);
            }
            if (mainConfig.contains("rewards.biasBoost")) {
                this.biasBoost = mainConfig.getDouble("rewards.biasBoost", 0.3);
            }
            if (mainConfig.contains("rewards.biasMultiplier")) {
                this.biasMultiplier = mainConfig.getDouble("rewards.biasMultiplier", 0.7);
            }
        }
        valid = true;
        return valid;
    }

    public boolean isValid() {
        return this.valid;
    }

    public String getName() {
        return eventName;
    }

    public String getType() {
        return this.eventType;
    }

    public List<String> getTriggers() {
        return triggers;
    }

    public List<WaveConfig> getWaves() {
        return waves;
    }

    public List<MobDefinition> getMobDefinitions() {
        return this.mobDefinitions;
    }

    public List<MobDefinition> getMobDefinitionsUpToTier(int maxTier) {
        return mobDefinitions.stream()
            .filter(def -> def.getTier() <= maxTier)
            .collect(Collectors.toList());
    }

    public boolean isDoorBreaker() {
        return this.doorBreaker;
    }
    public long getDoorHitCooldown() {
        return this.doorHitCooldownMs;
    }
    public double getDoorDamagePerHit() {
        return this.doorDamagePerHit;
    }
    public double getDoorDurability(Material door) {
        if (doorDurability.containsKey(door)) {
            return doorDurability.get(door);
        }
        return defaultDoorDurability;
    }

    public long getDurationTicks() {
        return this.durationSeconds * 20;
    }

    public int getCooldownSeconds() {
        return this.cooldownSeconds;
    }

    public boolean getEndEventDespawn() {
        return this.endEventDespawn;
    }

    public List<RaidRewardDrop> getRewardDrops() {
        return this.rewardDrops;
    }
    public int getRewardExperienceAmount() {
        return this.rewardExperienceAmount;
    }
    public boolean getScaleWithKillRate() {
        return this.scaleWithKillRate;
    }
    public double getBiasBoost() {
        return this.biasBoost;
    }
    public double getBiasMultiplier() {
        return this.biasMultiplier;
    }
}


