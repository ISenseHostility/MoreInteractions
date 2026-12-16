package tech.jarno.more_interactions.interaction;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import tech.jarno.more_interactions.ModTags;
import tech.jarno.more_interactions.MoreInteractions;
import tech.jarno.more_interactions.MoreInteractionsConfig;

/** Right-click a chicken with shears to pluck a feather. */
public final class FeatherPlucking {

    private FeatherPlucking() {
    }

    public static InteractionResult onInteract(Player player, Level level, InteractionHand hand, Entity target) {
        MoreInteractionsConfig.PluckFeathers config = MoreInteractions.config().pluckFeathers;
        ItemStack stack = player.getItemInHand(hand);
        if (!config.enabled || !ModTags.isShears(stack) || !ModTags.isChicken(target)) {
            return InteractionResult.PASS;
        }
        // Chicks have no feathers to spare, and a chicken that was just hurt needs a moment.
        if (!(target instanceof LivingEntity chicken) || !chicken.isAlive() || chicken.isBaby() || chicken.hurtTime > 0) {
            return InteractionResult.PASS;
        }

        if (level instanceof ServerLevel serverLevel) {
            level.playSound(null, chicken, SoundEvents.SHEEP_SHEAR, SoundSource.PLAYERS, 1.0f, 1.3f);
            chicken.spawnAtLocation(serverLevel, new ItemStack(Items.FEATHER), 1.0f);
            chicken.gameEvent(GameEvent.SHEAR, player);

            if (config.damage > 0) {
                chicken.hurtServer(serverLevel, level.damageSources().playerAttack(player), config.damage);
            }
            ToolDamage.damage(player, hand);
        }
        return InteractionResult.SUCCESS;
    }
}
