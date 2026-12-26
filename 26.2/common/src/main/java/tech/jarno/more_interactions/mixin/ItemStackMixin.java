package tech.jarno.more_interactions.mixin;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.jarno.more_interactions.interaction.BrokenToolDrops;

/**
 * Minecraft 26.1 and 26.2 tell {@code LivingEntity#onEquippedItemBroken} only which item broke. This keeps a copy of a
 * player's tool or armor while a hit may break it, so the broken-tool drop sees the item itself, with its own components.
 */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

    @Inject(method = "hurtAndBreak(ILnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;)V", at = @At("HEAD"))
    private void more_interactions$rememberTool(int amount, LivingEntity owner, EquipmentSlot slot, CallbackInfo ci) {
        ItemStack tool = (ItemStack) (Object) this;
        // Only copied when this hit may break the tool: most hits don't.
        if (owner instanceof Player && !owner.level().isClientSide() && tool.isDamageableItem()
                && tool.getDamageValue() + amount >= tool.getMaxDamage()) {
            BrokenToolDrops.rememberTool(tool.copy());
        }
    }

    @Inject(method = "hurtAndBreak(ILnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;)V", at = @At("RETURN"))
    private void more_interactions$forgetTool(int amount, LivingEntity owner, EquipmentSlot slot, CallbackInfo ci) {
        BrokenToolDrops.forgetTool();
    }
}
