package net.obmc.valheimraids.triggers;

import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.Biome;
import org.bukkit.entity.Player;

public final class TriggerContext {

    private final Player player;
    private final String playerName;
    private final Location location;
    private final World world;
    private final Biome biome;
    private final NamespacedKey biomeKey;
    private final String eventName;
    private final Object extra;

    private TriggerContext(Builder builder) {
        this.player = builder.player;
        this.playerName = builder.playerName;
        this.location = builder.location;
        this.world = builder.world;
        this.biome = builder.biome;
        this.biomeKey = builder.biomeKey;
        this.eventName = builder.eventName;
        this.extra = builder.extra;
    }

    public Player getPlayer() { return player; }
    public String getPlayerName() { return playerName; }
    public Location getLocation() { return location; }
    public World getWorld() { return world; }
    public Biome getBiome() { return biome; }
    public NamespacedKey getBiomeKey() { return biomeKey; }
    public String getEventName() { return eventName; }
    public Object getExtra() { return extra; }

    public static class Builder {
        private Player player;
        private String playerName;
        private Location location;
        private World world;
        private Biome biome;
        private NamespacedKey biomeKey;
        private String eventName;
        private Object extra;

        public Builder player(Player player) {
            this.player = player;
            this.playerName = player.getName();
            this.location = player.getLocation();
            this.world = player.getWorld();
            this.biome = location.getBlock().getBiome();
            this.biomeKey = biome.getKey();
            return this;
        }

        public Builder eventName(String eventName) {
            this.eventName = eventName;
            return this;
        }

        public Builder extra(Object extra) {
            this.extra = extra;
            return this;
        }

        public TriggerContext build() {
            return new TriggerContext(this);
        }
    }
}