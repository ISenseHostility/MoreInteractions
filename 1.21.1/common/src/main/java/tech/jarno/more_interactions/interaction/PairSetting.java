package tech.jarno.more_interactions.interaction;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import tech.jarno.more_interactions.MoreInteractions;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * A setting that pairs up blocks or items, one {@code "<id> -> <id>"} per entry, like crackBricks.bricks.
 * Entries that can't be read are logged and skipped. The pairs are read again whenever the setting changes.
 */
final class PairSetting<T> {

    private static final Pattern SEPARATOR = Pattern.compile("\\s*(?:->|=|,|;)\\s*");

    private final String name;
    private final String format;
    private final String kind;
    private final Registry<T> registry;
    private volatile Pairs<T> pairs = new Pairs<>(List.of(), Map.of());

    /**
     * @param name     the setting, for the log: "crackBricks.bricks"
     * @param format   what an entry looks like, for the log: "<block> -> <cracked block>"
     * @param kind     what the ids name, for the log: "block"
     * @param registry where the ids are looked up
     */
    PairSetting(String name, String format, String kind, Registry<T> registry) {
        this.name = name;
        this.format = format;
        this.kind = kind;
        this.registry = registry;
    }

    /** The pairs in {@code entries}, the setting's current value. */
    Map<T, T> pairs(List<String> entries) {
        Pairs<T> current = pairs;
        if (!current.source().equals(entries)) {
            current = parse(entries);
            pairs = current;
        }
        return current.pairs();
    }

    private Pairs<T> parse(List<String> entries) {
        Map<T, T> parsed = new HashMap<>();
        for (String entry : entries) {
            String[] parts = entry == null ? new String[0] : SEPARATOR.split(entry.trim());
            if (parts.length != 2) {
                MoreInteractions.LOGGER.warn("Ignoring {} entry \"{}\": expected \"{}\"", name, entry, format);
                continue;
            }
            Optional<T> from = find(parts[0]);
            Optional<T> to = find(parts[1]);
            if (from.isEmpty() || to.isEmpty()) {
                MoreInteractions.LOGGER.warn("Ignoring {} entry \"{}\": unknown {} \"{}\"", name, entry, kind, from.isEmpty() ? parts[0] : parts[1]);
                continue;
            }
            parsed.put(from.get(), to.get());
        }
        return new Pairs<>(Collections.unmodifiableList(new ArrayList<>(entries)), Map.copyOf(parsed));
    }

    private Optional<T> find(String id) {
        ResourceLocation location = ResourceLocation.tryParse(id.trim());
        return location == null ? Optional.empty() : registry.getOptional(location);
    }

    /** The parsed setting, kept until it changes. */
    private record Pairs<T>(List<String> source, Map<T, T> pairs) {
    }
}
