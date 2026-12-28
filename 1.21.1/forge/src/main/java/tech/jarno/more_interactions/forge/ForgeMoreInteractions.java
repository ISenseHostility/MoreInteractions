package tech.jarno.more_interactions.forge;

import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.forge.ForgeLoadContext;
import net.minecraft.world.InteractionResult;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import tech.jarno.more_interactions.MoreInteractions;
import tech.jarno.more_interactions.event.GameEvents;

@Mod(MoreInteractions.MOD_ID)
public class ForgeMoreInteractions {

    public ForgeMoreInteractions(FMLJavaModLoadingContext modContext) {
        ForgeLoadContext context = new ForgeLoadContext(modContext.getModEventBus());
        Balm.initializeMod(MoreInteractions.MOD_ID, context, registrars -> MoreInteractions.initialize());

        // Clicks are handled after other mods had their say, so a mod that protects land can refuse them first.
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOW, ForgeMoreInteractions::onEntityInteract);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOW, ForgeMoreInteractions::onRightClickBlock);
        MinecraftForge.EVENT_BUS.addListener(ForgeMoreInteractions::onLeftClickBlock);
        MinecraftForge.EVENT_BUS.addListener(ForgeMoreInteractions::onItemUseFinished);
        MinecraftForge.EVENT_BUS.addListener(ForgeMoreInteractions::onServerStarting);
        // Broken tools are hooked in by ItemStackMixin (more_interactions.forge.mixins.json).
    }

    private static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        InteractionResult result = GameEvents.onEntityInteract(event.getEntity(), event.getLevel(), event.getHand(), event.getTarget());
        if (result != InteractionResult.PASS) {
            event.setCancellationResult(result);
            event.setCanceled(true);
        }
    }

    private static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        // Another mod can also deny only the use of items here, like a mod that protects land.
        if (event.getUseItem() == Event.Result.DENY) {
            return;
        }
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

    private static void onServerStarting(ServerStartingEvent event) {
        GameEvents.onServerStarting();
    }
}
