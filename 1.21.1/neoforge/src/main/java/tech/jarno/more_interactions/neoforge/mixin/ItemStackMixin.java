package tech.jarno.more_interactions.neoforge.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.jarno.more_interactions.event.GameEvents;

import java.util.function.Consumer;

/**
 * Tells the shared code when a player's tool or armor breaks, with a copy taken just before it does. NeoForge's own
 * PlayerDestroyItemEvent only comes from some of the places that wear out a tool, and never for armor. Every other
 * hurtAndBreak ends up in this one on NeoForge, which hands it the entity rather than only a player.
 */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

    @Inject(method = "hurtAndBreak(ILnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Ljava/util/function/Consumer;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V"))
    private void more_interactions$onBreak(int amount, ServerLevel level, @Nullable LivingEntity entity, Consumer<Item> onBreak, CallbackInfo ci) {
        if (entity instanceof Player player) {
            GameEvents.onToolBroken(player, ((ItemStack) (Object) this).copy());
        }
    }
}
