package tech.jarno.more_interactions.mixin;

import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Smoke test builds only: the id of the teleport a player's connection waits for the client to confirm.
 * An accessor rather than reflection, because the field has another name at runtime on Fabric and Forge.
 */
@Mixin(ServerGamePacketListenerImpl.class)
public interface SmokeTestConnectionAccessor {

    @Accessor("awaitingTeleport")
    int getAwaitingTeleport();
}
