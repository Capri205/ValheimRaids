package net.obmc.valheimraids.util;

import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.bukkit.NamespacedKey;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.obmc.valheimraids.ValheimRaids;

public class ConfigUtils {
    
    static Logger log = LoggerFactory.getLogger(ValheimRaids.class);

    /**
     * Parses a comma-separated string of namespaced keys, optionally prefixed with "biome:",
     * and returns a validated Set of NamespacedKey objects.
     *
     * @param input a comma separated string prefixed with type
     * @return a set of valid NamespacedKey objects, or an empty set if none are valid
     */
    public static Set<NamespacedKey> parseNamespacedKeys(String input) {
        if (input == null || input.trim().isEmpty()) {
            return Collections.emptySet();
        }

        return Arrays.stream(input.split(","))
            .map(String::trim)
            .map(s -> s.startsWith("biome:") ? s.substring("biome:".length()) : s)
            .map(s -> {
                String[] parts = s.split(":");
                if (parts.length == 2 && isValidNamespace(parts[0]) && isValidKey(parts[1])) {
                    return new NamespacedKey(parts[0], parts[1]);
                } else {
                    return null;
                }
            })
            .filter(key -> key != null)
            .collect(Collectors.toSet());
    }

    private static boolean isValidNamespace(String namespace) {
        return namespace.matches("[a-z0-9_.-]+");
    }

    private static boolean isValidKey(String key) {
        return key.matches("[a-z0-9_/.-]+");
    }

    public static int getIntSafe(String key, int defaultValue) {
        int value = defaultValue;
        try {
            value = Integer.parseInt(key);
        } catch (NumberFormatException e) {
            value = defaultValue;
        }
        return value;
    }
    public static int getIntSafe(Map<?, ?> map, String key, int defaultValue) {
        Object value = map.get(key);
        return value instanceof Number ? ((Number) value).intValue() : defaultValue;
    }

    public static long getLongSafe(Map<?, ?> map, String key, long defaultValue) {
        Object value = map.get(key);
        return value instanceof Number ? ((Number) value).longValue() : defaultValue;
    }

    public static boolean getBooleanSafe(Map<?, ?> map, String key, boolean defaultValue) {
        Object value = map.get(key);
        return value instanceof Boolean ? (Boolean) value : defaultValue;
    }

    public static String getStringSafe(Map<?, ?> map, String key, String defaultValue) {
        Object value = map.get(key);
        return value instanceof String ? (String) value : defaultValue;
    }

    public static double getDoubleSafe(Map<?,?> map, String key, double defaultValue) {
        Object value = map.get(key);
        return value instanceof Number ? ((Number) value).doubleValue() : defaultValue;
    }
}