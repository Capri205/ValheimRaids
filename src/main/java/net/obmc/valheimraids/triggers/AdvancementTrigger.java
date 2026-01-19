package net.obmc.valheimraids.triggers;

import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.advancement.Advancement;
import org.bukkit.advancement.AdvancementProgress;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.obmc.valheimraids.ValheimRaids;

public class AdvancementTrigger implements RaidTrigger {

    static Logger log = LoggerFactory.getLogger(ValheimRaids.class);

    private final NamespacedKey advancementKey;

    public AdvancementTrigger(NamespacedKey key) {
        this.advancementKey = key;
    }

    @Override
    public boolean isTriggered(TriggerContext ctx) {
        Advancement adv = Bukkit.getAdvancement(advancementKey);
        if (adv == null) return false;

        AdvancementProgress progress = ctx.getPlayer().getAdvancementProgress(adv);
log.info("debug - checking advancement: " + progress.getAdvancement().getKey().value());
        return progress.isDone();
    }

    @Override
    public String getKey() {
        return this.advancementKey.getKey();
    }

    @Override
    public TriggerType getType() {
        return TriggerType.ADVANCEMENT;
    }
}

