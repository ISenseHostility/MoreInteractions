package tech.jarno.more_interactions.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.jarno.more_interactions.event.GameEvents;

import java.util.function.Consumer;

/**
 * Tells the shared code when a player's tool or armor breaks, with a copy taken just before it does. Forge's own
 * PlayerDestroyItemEvent only comes from some of the places that wear out a tool, and never for armor, so both
 * loaders use this instead.
 */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

    @Inject(method = "hurtAndBreak", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V"))
    private <T extends LivingEntity> void more_interactions$onBreak(int amount, T entity, Consumer<T> onBroken, CallbackInfo ci) {
        if (entity instanceof Player player) {
            GameEvents.onToolBroken(player, ((ItemStack) (Object) this).copy());
        }
    }
}
