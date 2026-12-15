package tech.jarno.more_interactions.fabric.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.jarno.more_interactions.event.GameEvents;

/** Tells the shared code when an entity finished eating or drinking something. */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Shadow
    protected ItemStack useItem;

    @Unique
    private ItemStack more_interactions$usedItem = ItemStack.EMPTY;

    @Inject(method = "completeUsingItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;finishUsingItem(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/world/item/ItemStack;"))
    private void more_interactions$beforeFinishUsingItem(CallbackInfo ci) {
        more_interactions$usedItem = useItem.copy();
    }

    @Inject(method = "completeUsingItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;finishUsingItem(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/world/item/ItemStack;", shift = At.Shift.AFTER))
    private void more_interactions$afterFinishUsingItem(CallbackInfo ci) {
        ItemStack used = more_interactions$usedItem;
        more_interactions$usedItem = ItemStack.EMPTY;
        GameEvents.onItemUseFinished((LivingEntity) (Object) this, used);
    }
}
