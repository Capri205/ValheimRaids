package net.obmc.valheimraids.config;

public class WaveConfig {

    private final int count;
    private final long delayTicks;
    private final int maxActiveMobs;
    private final long spawnCooldownTicks;
    private final int mobTier;
    private final boolean adaptiveDelay;

    public WaveConfig(int count, long delayTicks, int maxActiveMobs, long spawnCooldownTicks, int mobTier, boolean adaptiveDelay) {
        this.count = count;
        this.delayTicks = delayTicks;
        this.maxActiveMobs = maxActiveMobs;
        this.spawnCooldownTicks = spawnCooldownTicks;
        this.mobTier = mobTier;
        this.adaptiveDelay = adaptiveDelay;
    }

    // Optional getters if you prefer encapsulation
    public int getCount() {
        return count;
    }

    public long getDelayTicks() {
        return delayTicks;
    }

    public int getMaxActiveMobs() {
        return maxActiveMobs;
    }

    public long getSpawnCooldownTicks() {
        return spawnCooldownTicks;
    }

    public int getMobTier() {
        return mobTier;
    }

    public boolean isAdaptiveDelay() {
        return adaptiveDelay;
    }
}
