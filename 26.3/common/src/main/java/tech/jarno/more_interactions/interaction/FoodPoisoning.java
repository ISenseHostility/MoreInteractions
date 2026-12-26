package tech.jarno.more_interactions.interaction;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ConsumeEffect;
import tech.jarno.more_interactions.ModTags;
import tech.jarno.more_interactions.MoreInteractions;
import tech.jarno.more_interactions.MoreInteractionsConfig;

/**
 * Eating raw meat or fish can give you food poisoning: the Hunger effect. A message and a sound tell it apart from
 * the Hunger some foods give by themselves. Both come from vanilla, so players without the mod get them too.
 */
public final class FoodPoisoning {

    /** The message's translation key. The English text comes along for players without the mod. */
    public static final String MESSAGE = "more_interactions.food_poisoning";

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
        if (config.message) {
            player.sendOverlayMessage(Component.translatableWithFallback(MESSAGE, "You got food poisoning from %s", food.getHoverName()));
        }
        if (config.sound) {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.FOX_SPIT, SoundSource.PLAYERS, 1.0f, 0.7f);
        }
    }

    /**
     * The chance to roll for food poisoning after eating {@code food}, from 0 to 1. Food that can give Hunger by
     * itself, like raw chicken, already had that chance: it counts toward the configured chance, so raw chicken
     * isn't more likely to poison you than any other raw food.
     */
    private static double chanceOnTop(ItemStack food, int chancePercent) {
        double chance = Math.clamp(chancePercent, 0, 100) / 100.0;
        double own = hungerChanceOf(food);
        return own >= 1.0 ? 0.0 : Math.max(0.0, (chance - own) / (1.0 - own));
    }

    /** The chance, from 0 to 1, that eating {@code food} gives Hunger by itself (raw chicken: 0.3). */
    public static double hungerChanceOf(ItemStack food) {
        Consumable consumable = food.get(DataComponents.CONSUMABLE);
        if (consumable == null) {
            return 0.0;
        }
        double none = 1.0;
        for (ConsumeEffect effect : consumable.onConsumeEffects()) {
            if (effect instanceof ApplyStatusEffectsConsumeEffect apply
                    && apply.effects().stream().anyMatch(instance -> instance.is(MobEffects.HUNGER))) {
                none *= 1.0 - apply.probability();
            }
        }
        return 1.0 - none;
    }
}
