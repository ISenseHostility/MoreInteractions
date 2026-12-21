package tech.jarno.more_interactions.forge.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
 * Tells the shared code when a player's tool breaks, with a copy taken just before it does. Forge's own
 * PlayerDestroyItemEvent can't be used for this: for a tool that breaks on a hit, it only comes from inside
 * hurtAndBreak, after the stack was used up, so the event no longer knows which tool it was.
 */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

    @Inject(method = "hurtAndBreak(ILnet/minecraft/server/level/ServerLevel;Lnet/minecraft/server/level/ServerPlayer;Ljava/util/function/Consumer;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V"))
    private void more_interactions$onBreak(int amount, ServerLevel level, @Nullable ServerPlayer player, Consumer<Item> onBreak, CallbackInfo ci) {
        if (player != null) {
            GameEvents.onToolBroken(player, ((ItemStack) (Object) this).copy());
        }
    }
}
