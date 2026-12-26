package tech.jarno.more_interactions.mixin;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.jarno.more_interactions.event.GameEvents;
import tech.jarno.more_interactions.interaction.BrokenToolDrops;

/**
 * Tells the shared code when a player's tool or armor breaks. Vanilla calls this for every equipped item that runs
 * out of durability, however it was used, so it works the same on every loader. The broken item itself comes
 * from {@link ItemStackMixin}.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Inject(method = "onEquippedItemBroken", at = @At("HEAD"))
    private void more_interactions$onEquippedItemBroken(Item brokenItem, EquipmentSlot slot, CallbackInfo ci) {
        if ((Object) this instanceof Player player) {
            GameEvents.onToolBroken(player, BrokenToolDrops.brokenTool(brokenItem));
        }
    }
}
