package net.obmc.valheimraids.events;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.obmc.valheimraids.ValheimRaids;

public class RaidProgressTracker {

    static Logger log = LoggerFactory.getLogger(ValheimRaids.class);

    private int spawned;
    private int killed;

    public RaidProgressTracker() {
        this.spawned = 0;
        this.killed = 0;
    }

    public void recordSpawn() {
        this.spawned++;
    }
    public void recordKill() {
        this.killed++;
    }

    public int getSpawnedCount() {
        return this.spawned;
    }

    public int getKilledCount() {
        return this.killed;
    }
    public double getKillRate() {
        return (double) this.killed / this.spawned;
    }    
}
