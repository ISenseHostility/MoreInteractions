package tech.jarno.more_interactions.mixin;

import net.minecraft.world.level.block.Blocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.jarno.more_interactions.smoketest.OtherMod;

/** Smoke test builds only: registers the blocks of a pretend other mod, right after air. */
@Mixin(Blocks.class)
public abstract class SmokeTestBlocksMixin {

    @Inject(method = "<clinit>", at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/block/Blocks;AIR:Lnet/minecraft/world/level/block/Block;", ordinal = 0, shift = At.Shift.AFTER))
    private static void more_interactions$registerOtherMod(CallbackInfo ci) {
        OtherMod.registerBlocks();
    }
}
