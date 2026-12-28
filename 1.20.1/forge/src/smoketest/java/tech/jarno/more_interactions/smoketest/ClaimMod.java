package tech.jarno.more_interactions.smoketest;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.Event;

/** Smoke test builds only: stands in for a mod that protects land. It starts listening long after More Interactions did. */
final class ClaimMod {

    private ClaimMod() {
    }

    /** Refuses every click on {@code claimed} and {@code animal}, and denies only the use of items on {@code denied}. */
    static void protect(BlockPos claimed, BlockPos denied, Entity animal) {
        MinecraftForge.EVENT_BUS.addListener((PlayerInteractEvent.RightClickBlock event) -> {
            if (event.getPos().equals(claimed)) {
                event.setCancellationResult(InteractionResult.FAIL);
                event.setCanceled(true);
            } else if (event.getPos().equals(denied)) {
                event.setUseItem(Event.Result.DENY);
            }
        });
        MinecraftForge.EVENT_BUS.addListener((PlayerInteractEvent.EntityInteract event) -> {
            if (event.getTarget() == animal) {
                event.setCancellationResult(InteractionResult.FAIL);
                event.setCanceled(true);
            }
        });
    }
}
