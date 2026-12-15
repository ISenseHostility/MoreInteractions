package tech.jarno.more_interactions.interaction;

import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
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
        int chance = Mth.clamp(config.chance, 0, 100);
        if (amplifier < 0 || duration == 0 || player.getRandom().nextInt(100) >= chance) {
            return;
        }

        player.addEffect(new MobEffectInstance(MobEffects.HUNGER, duration, amplifier));
    }
}
