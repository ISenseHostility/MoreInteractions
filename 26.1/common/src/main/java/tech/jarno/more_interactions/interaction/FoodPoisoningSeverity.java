package tech.jarno.more_interactions.interaction;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.Difficulty;

/**
 * How bad food poisoning is: the level of the Hunger effect it gives.
 * Balm needs config enums to be {@link StringRepresentable}; the config file uses the names as they are (AUTO, WEAK, ...).
 */
public enum FoodPoisoningSeverity implements StringRepresentable {
    /** Follows the world's difficulty: none on Peaceful, WEAK on Easy, MILD on Normal, SEVERE on Hard. */
    AUTO,
    /** Hunger I. */
    WEAK,
    /** Hunger II. */
    MILD,
    /** Hunger III. */
    SEVERE;

    @Override
    public String getSerializedName() {
        return name();
    }

    /** The Hunger amplifier for this severity, or -1 for no food poisoning at all. */
    public int amplifier(Difficulty difficulty) {
        return switch (this) {
            case AUTO -> switch (difficulty) {
                case PEACEFUL -> -1;
                case EASY -> 0;
                case NORMAL -> 1;
                case HARD -> 2;
            };
            case WEAK -> 0;
            case MILD -> 1;
            case SEVERE -> 2;
        };
    }
}
