package tech.jarno.more_interactions.forge;

import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.forge.platform.runtime.ForgeLoadContext;
import net.minecraft.world.InteractionResult;
import net.minecraftforge.common.util.Result;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.listener.Priority;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import tech.jarno.more_interactions.MoreInteractions;
import tech.jarno.more_interactions.event.GameEvents;

@Mod(MoreInteractions.MOD_ID)
public class ForgeMoreInteractions {

    public ForgeMoreInteractions(FMLJavaModLoadingContext modContext) {
        ForgeLoadContext context = new ForgeLoadContext(modContext.getModBusGroup());
        Balm.initializeMod(MoreInteractions.MOD_ID, context, registrars -> MoreInteractions.initialize());

        // Clicks are handled after other mods had their say, so a mod that protects land can refuse them first.
        PlayerInteractEvent.EntityInteractSpecific.BUS.addListener(Priority.LOW, ForgeMoreInteractions::onEntityInteract);
        PlayerInteractEvent.RightClickBlock.BUS.addListener(Priority.LOW, ForgeMoreInteractions::onRightClickBlock);
        PlayerInteractEvent.LeftClickBlock.BUS.addListener(ForgeMoreInteractions::onLeftClickBlock);
        LivingEntityUseItemEvent.Finish.BUS.addListener(ForgeMoreInteractions::onItemUseFinished);
        ServerStartingEvent.BUS.addListener(event -> GameEvents.onServerStarting());
        // Broken tools are hooked in by the common LivingEntityMixin.
    }

    /** Returns true, which cancels the event, when the click was used. */
    private static boolean onEntityInteract(PlayerInteractEvent.EntityInteractSpecific event) {
        InteractionResult result = GameEvents.onEntityInteract(event.getEntity(), event.getLevel(), event.getHand(), event.getTarget());
        return cancelWith(event, result);
    }

    /** Returns true, which cancels the event, when the click was used. */
    private static boolean onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        // Another mod can also deny only the use of items here, like a mod that protects land.
        if (event.getUseItem() == Result.DENY) {
            return false;
        }
        InteractionResult result = GameEvents.onUseBlock(event.getEntity(), event.getLevel(), event.getHand(), event.getHitVec());
        return cancelWith(event, result);
    }

    private static boolean cancelWith(PlayerInteractEvent event, InteractionResult result) {
        if (result == InteractionResult.PASS) {
            return false;
        }
        event.setCancellationResult(result);
        return true;
    }

    private static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (event.getAction() == PlayerInteractEvent.LeftClickBlock.Action.START) {
            GameEvents.onPunchBlock(event.getEntity(), event.getLevel(), event.getPos());
        }
    }

    private static void onItemUseFinished(LivingEntityUseItemEvent.Finish event) {
        GameEvents.onItemUseFinished(event.getEntity(), event.getItem());
    }
}
