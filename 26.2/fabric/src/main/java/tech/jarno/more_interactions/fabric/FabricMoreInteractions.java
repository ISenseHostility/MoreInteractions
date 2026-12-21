package tech.jarno.more_interactions.fabric;

import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.fabric.platform.runtime.FabricLoadContext;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.world.InteractionResult;
import tech.jarno.more_interactions.MoreInteractions;
import tech.jarno.more_interactions.event.GameEvents;

public class FabricMoreInteractions implements ModInitializer {

    @Override
    public void onInitialize() {
        Balm.initializeMod(MoreInteractions.MOD_ID, FabricLoadContext.INSTANCE, registrars -> MoreInteractions.initialize());

        UseEntityCallback.EVENT.register((player, level, hand, entity, hitResult) ->
                GameEvents.onEntityInteract(player, level, hand, entity));
        UseBlockCallback.EVENT.register(GameEvents::onUseBlock);
        AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) -> {
            GameEvents.onPunchBlock(player, level, pos);
            return InteractionResult.PASS;
        });
        ServerLifecycleEvents.SERVER_STARTING.register(server -> GameEvents.onServerStarting());
        // Finished eating is hooked in by LivingEntityMixin, broken tools by the common LivingEntityMixin.
    }
}
