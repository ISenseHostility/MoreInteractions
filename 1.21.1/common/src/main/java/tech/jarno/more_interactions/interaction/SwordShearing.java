package tech.jarno.more_interactions.interaction;

import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Shearable;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import tech.jarno.more_interactions.ModTags;
import tech.jarno.more_interactions.MoreInteractions;
import tech.jarno.more_interactions.MoreInteractionsConfig;

/** Right-click a sheep with a sword to shear it, hurting it a little. */
public final class SwordShearing {

    private SwordShearing() {
    }

    public static InteractionResult onInteract(Player player, Level level, InteractionHand hand, Entity target) {
        MoreInteractionsConfig.ShearWithSword config = MoreInteractions.config().shearWithSword;
        ItemStack stack = player.getItemInHand(hand);
        if (!config.enabled || !ModTags.isSword(stack) || !ModTags.isSheep(target)) {
            return InteractionResult.PASS;
        }
        if (!(target instanceof LivingEntity sheep) || !sheep.isAlive() || sheep.isBaby() || sheep.hurtTime > 0) {
            return InteractionResult.PASS;
        }
        // A click lets go of a sheep you lead, as usual.
        // Shears, a lead, name tag, dye or wheat in the other hand are used on the sheep as usual; sneak to shear instead.
        if (OtherHand.usedOnLead(player, target) || OtherHand.usedOn(player, hand, target)) {
            return InteractionResult.PASS;
        }
        if (target instanceof Shearable shearable && !shearable.readyForShearing()) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide()) {
            if (target instanceof Shearable shearable) {
                shearable.shear(SoundSource.PLAYERS);
            } else {
                // A modded sheep that isn't shearable the vanilla way: drop wool for it.
                level.playSound(null, sheep, SoundEvents.SHEEP_SHEAR, SoundSource.PLAYERS, 1.0f, 1.0f);
                sheep.spawnAtLocation(new ItemStack(Items.WHITE_WOOL, 1 + sheep.getRandom().nextInt(2)), 1);
            }
            sheep.gameEvent(GameEvent.SHEAR, player);
            // Tufts of wool fly off: a sword isn't as neat as shears.
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(woolOf(sheep))),
                        sheep.getX(), sheep.getY(0.6), sheep.getZ(), 12, 0.3, 0.2, 0.3, 0.05);
            }

            if (config.damage > 0) {
                sheep.hurt(level.damageSources().playerAttack(player), config.damage);
            }
            ToolDamage.damage(player, hand);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    /** The wool a sheep grows: its own color, or white for a modded sheep. */
    private static Item woolOf(LivingEntity sheep) {
        DyeColor color = sheep instanceof Sheep vanilla ? vanilla.getColor() : DyeColor.WHITE;
        return BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace(color.getName() + "_wool"));
    }
}
