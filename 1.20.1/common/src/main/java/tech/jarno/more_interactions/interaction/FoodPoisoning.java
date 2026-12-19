package tech.jarno.more_interactions.interaction;

import com.mojang.datafixers.util.Pair;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import tech.jarno.more_interactions.ModTags;
import tech.jarno.more_interactions.MoreInteractions;
import tech.jarno.more_interactions.MoreInteractionsConfig;

/** Eating raw meat or fish can give you food poisoning: the Hunger effect. */
public final class FoodPoisoning {

    private FoodPoisoning() {
    }

    /** Called on the server after a player finished eating {@code food}. */
    public static void onFoodEaten(Player player, ItemStack food) {
        MoreInteractionsConfig.FoodPoisoning config = MoreInteractions.config().foodPoisoning;
        if (!config.enabled || player.getAbilities().instabuild || !food.is(ModTags.GIVES_FOOD_POISONING)) {
            return;
        }

        int amplifier = config.severity.amplifier(player.level().getDifficulty());
        int duration = Math.max(0, config.durationSeconds) * 20;
        if (amplifier < 0 || duration == 0 || player.getRandom().nextDouble() >= chanceOnTop(food, config.chance)) {
            return;
        }

        player.addEffect(new MobEffectInstance(MobEffects.HUNGER, duration, amplifier));
    }

    /**
     * The chance to roll for food poisoning after eating {@code food}, from 0 to 1. Food that can give Hunger by
     * itself, like raw chicken, already had that chance: it counts toward the configured chance, so raw chicken
     * isn't more likely to poison you than any other raw food.
     */
    private static double chanceOnTop(ItemStack food, int chancePercent) {
        double chance = Mth.clamp(chancePercent, 0, 100) / 100.0;
        double own = hungerChanceOf(food);
        return own >= 1.0 ? 0.0 : Math.max(0.0, (chance - own) / (1.0 - own));
    }

    /** The chance, from 0 to 1, that eating {@code food} gives Hunger by itself (raw chicken: 0.3). */
    public static double hungerChanceOf(ItemStack food) {
        FoodProperties properties = food.getItem().getFoodProperties();
        if (properties == null) {
            return 0.0;
        }
        double none = 1.0;
        for (Pair<MobEffectInstance, Float> effect : properties.getEffects()) {
            if (effect.getFirst() != null && effect.getFirst().getEffect() == MobEffects.HUNGER) {
                none *= 1.0 - effect.getSecond();
            }
        }
        return 1.0 - none;
    }
}
