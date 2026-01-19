package net.obmc.valheimraids.triggers;
 
public interface RaidTrigger {
    TriggerType getType();
    String getKey();
    boolean isTriggered(TriggerContext context);
}

