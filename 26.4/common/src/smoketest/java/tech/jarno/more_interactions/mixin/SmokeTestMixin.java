package tech.jarno.more_interactions.mixin;

import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.jarno.more_interactions.smoketest.SmokeTest;

import java.util.function.BooleanSupplier;

/** Smoke test builds only: runs the self-test once per server tick. */
@Mixin(MinecraftServer.class)
public abstract class SmokeTestMixin {

    @Inject(method = "tickServer", at = @At("TAIL"))
    private void more_interactions$runSmokeTest(BooleanSupplier haveTime, CallbackInfo ci) {
        SmokeTest.tick((MinecraftServer) (Object) this);
    }
}
