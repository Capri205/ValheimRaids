package net.obmc.valheimraids.events;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.obmc.valheimraids.ValheimRaids;
import net.obmc.valheimraids.config.RaidEventConfig;
import net.obmc.valheimraids.config.RaidRewardDrop;

public class RaidRewards {

    static Logger log = LoggerFactory.getLogger(ValheimRaids.class);

    private final Player player;
    private final RaidEventConfig config;
    private final RaidProgressTracker tracker;

    public RaidRewards(Player player, RaidEventConfig config, RaidProgressTracker tracker) {
        this.player = player;
        this.config = config;
        this.tracker = tracker;
    }

    /*
    // rewardSofteningMode:
    //   linear: scaledChance = configChance * killRate
    //   sqrt: scaledChance = configChance * sqrt(killRate)
    //   weighted: scaledChance = configChance * (bias + (1 - bias) * killRate)
    // rewardBias:
    //   Only applies to weighted.
    //   Example: bias = 0.3 → half‑clear gives ~65% of configChance.
    */
    public void distributeRewards() {

        double killRate = tracker.getKillRate();

        // let's not reward a chicken
        if (killRate <= 0.0) {
            log.info("chicken man get no bling");
            return;
        }
        double biasBoost = config.getBiasBoost();        // flat boost
        double biasMultiplier = config.getBiasMultiplier(); // scales killRate
        double effectiveRate = killRate * biasMultiplier + biasBoost;
        if (effectiveRate > 1.0) effectiveRate = 1.0;

        int xp = (int) (config.getRewardExperienceAmount() * effectiveRate);
        if (xp > 0) player.giveExp(xp);
        int rewardCount = 0;
        List<String> rewards = new ArrayList<>();
        for (RaidRewardDrop drop : config.getRewardDrops()) {
            int scaledAmount = (int) Math.ceil(drop.getAmount() * effectiveRate);
            if (scaledAmount > 0) {
                ItemStack item = new ItemStack(drop.getMaterial(), scaledAmount);
                player.getWorld().dropItemNaturally(player.getLocation(), item);
                rewardCount += scaledAmount;
                rewards.add(drop.getMaterial().toString().toLowerCase() + " x" + scaledAmount);
            }
        }
        if (xp > 0) {
            rewards.add("exp x" + xp);
        }
        if (rewardCount > 0 || xp > 0) {
            Component rewardMsg = Component.text("Congratulations! ", NamedTextColor.GREEN)
                .append(Component.text(String.join(", ", rewards), NamedTextColor.GOLD));

            player.sendMessage(rewardMsg);
        }
    }
}
