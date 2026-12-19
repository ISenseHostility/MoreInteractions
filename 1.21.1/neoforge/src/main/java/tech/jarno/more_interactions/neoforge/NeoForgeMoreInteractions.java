package tech.jarno.more_interactions.neoforge;

import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.neoforge.NeoForgeLoadContext;
import net.minecraft.world.InteractionResult;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerDestroyItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import tech.jarno.more_interactions.MoreInteractions;
import tech.jarno.more_interactions.event.GameEvents;

@Mod(MoreInteractions.MOD_ID)
public class NeoForgeMoreInteractions {

    public NeoForgeMoreInteractions(IEventBus modEventBus) {
        NeoForgeLoadContext context = new NeoForgeLoadContext(modEventBus);
        Balm.initializeMod(MoreInteractions.MOD_ID, context, registrars -> MoreInteractions.initialize());

        NeoForge.EVENT_BUS.addListener(NeoForgeMoreInteractions::onEntityInteract);
        NeoForge.EVENT_BUS.addListener(NeoForgeMoreInteractions::onRightClickBlock);
        NeoForge.EVENT_BUS.addListener(NeoForgeMoreInteractions::onLeftClickBlock);
        NeoForge.EVENT_BUS.addListener(NeoForgeMoreInteractions::onItemUseFinished);
        NeoForge.EVENT_BUS.addListener(NeoForgeMoreInteractions::onToolBroken);
        NeoForge.EVENT_BUS.addListener(NeoForgeMoreInteractions::onServerStarting);
    }

    private static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        InteractionResult result = GameEvents.onEntityInteract(event.getEntity(), event.getLevel(), event.getHand(), event.getTarget());
        if (result != InteractionResult.PASS) {
            event.setCancellationResult(result);
            event.setCanceled(true);
        }
    }

    private static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        InteractionResult result = GameEvents.onUseBlock(event.getEntity(), event.getLevel(), event.getHand(), event.getHitVec());
        if (result != InteractionResult.PASS) {
            event.setCancellationResult(result);
            event.setCanceled(true);
        }
    }

    private static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (event.getAction() == PlayerInteractEvent.LeftClickBlock.Action.START) {
            GameEvents.onPunchBlock(event.getEntity(), event.getLevel(), event.getPos());
        }
    }

    private static void onItemUseFinished(LivingEntityUseItemEvent.Finish event) {
        GameEvents.onItemUseFinished(event.getEntity(), event.getItem());
    }

    private static void onToolBroken(PlayerDestroyItemEvent event) {
        GameEvents.onToolBroken(event.getEntity(), event.getOriginal());
    }

    private static void onServerStarting(ServerStartingEvent event) {
        GameEvents.onServerStarting();
    }
}
