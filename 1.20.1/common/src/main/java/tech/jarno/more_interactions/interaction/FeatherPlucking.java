package tech.jarno.more_interactions.interaction;

import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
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

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Right-click a chicken with shears to pluck a feather. The chicken needs a while to grow it back. */
public final class FeatherPlucking {

    /**
     * When each plucked chicken has grown its feather back, in game time. Only the server keeps this, and only
     * in memory: nothing is added to the world, so after a restart every chicken can be plucked again.
     */
    private static final Map<UUID, Long> REGROWN_AT = new HashMap<>();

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

        // A click lets go of a chicken you lead, as usual.
        // Seeds, a lead or a name tag in the other hand are used on the chicken as usual; sneak to pluck instead.
        if (OtherHand.usedOnLead(player, target) || OtherHand.usedOn(player, hand, target)) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide()) {
            long now = level.getGameTime();
            if (REGROWN_AT.getOrDefault(chicken.getUUID(), Long.MIN_VALUE) > now) {
                // No feather to pluck yet. The client can't know, so its click only swings the shears.
                return InteractionResult.PASS;
            }
            if (config.regrowSeconds > 0) {
                forgetRegrown(now);
                REGROWN_AT.put(chicken.getUUID(), now + config.regrowSeconds * 20L);
            }

            level.playSound(null, chicken, SoundEvents.SHEEP_SHEAR, SoundSource.PLAYERS, 1.0f, 1.3f);
            chicken.spawnAtLocation(Items.FEATHER, 1);
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.FEATHER)),
                        chicken.getX(), chicken.getY(0.6), chicken.getZ(), 8, 0.2, 0.15, 0.2, 0.05);
            }
            chicken.gameEvent(GameEvent.SHEAR, player);

            if (config.damage > 0) {
                chicken.hurt(level.damageSources().playerAttack(player), config.damage);
            }
            ToolDamage.damage(player, hand);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    /** Forgets every chicken, for a server that's starting (singleplayer can start one world after another). */
    public static void reset() {
        REGROWN_AT.clear();
    }

    /** Drops the chickens that have grown their feather back, so the map doesn't keep growing. */
    private static void forgetRegrown(long now) {
        if (REGROWN_AT.size() >= 64) {
            REGROWN_AT.values().removeIf(regrownAt -> regrownAt <= now);
        }
    }
}
