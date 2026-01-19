package net.obmc.valheimraids.config;

import org.bukkit.Material;

public class RaidRewardDrop {

    private final String type;
    private final Material material;
    private final int amount;

    public RaidRewardDrop(String type, Material material, int amount) {
        this.type = type;
        this.material = material;
        this.amount = amount;
    }

    public String getType() {
        return this.type;
    }

    public Material getMaterial() {
        return this.material;
    }

    public int getAmount() {
        return this.amount;
    }
}
