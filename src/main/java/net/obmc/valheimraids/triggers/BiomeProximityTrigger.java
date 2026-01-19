package net.obmc.valheimraids.triggers;

import org.bukkit.NamespacedKey;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.obmc.valheimraids.ValheimRaids;

public class BiomeProximityTrigger implements RaidTrigger {

    static Logger log = LoggerFactory.getLogger(ValheimRaids.class);

    private final NamespacedKey biomeKey;

    public BiomeProximityTrigger(NamespacedKey biomeKey) {
        this.biomeKey = biomeKey;
    }

    @Override
    public boolean isTriggered(TriggerContext ctx) {
log.info("debug - checking biome " + ctx.getBiomeKey().getKey());
        return this.biomeKey.equals(ctx.getBiomeKey());
    }

    @Override
    public String getKey() {
        return this.biomeKey.getKey();
    }

    @Override
    public TriggerType getType() {
        return TriggerType.BIOME;
    }
}



