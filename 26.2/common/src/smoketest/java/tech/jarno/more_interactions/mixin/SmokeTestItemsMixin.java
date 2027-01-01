package tech.jarno.more_interactions.mixin;

import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.jarno.more_interactions.smoketest.OtherMod;

/** Smoke test builds only: registers the items of a pretend other mod, right after air. */
@Mixin(Items.class)
public abstract class SmokeTestItemsMixin {

    @Inject(method = "<clinit>", at = @At(value = "FIELD", target = "Lnet/minecraft/world/item/Items;AIR:Lnet/minecraft/world/item/Item;", ordinal = 0, shift = At.Shift.AFTER))
    private static void more_interactions$registerOtherMod(CallbackInfo ci) {
        OtherMod.registerItems();
    }
}
