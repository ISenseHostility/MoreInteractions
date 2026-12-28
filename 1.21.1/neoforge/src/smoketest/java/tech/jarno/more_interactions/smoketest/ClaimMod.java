package tech.jarno.more_interactions.smoketest;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** Smoke test builds only: stands in for a mod that protects land. It starts listening long after More Interactions did. */
final class ClaimMod {

    private ClaimMod() {
    }

    /** Refuses every click on {@code claimed} and {@code animal}, and denies only the use of items on {@code denied}. */
    static void protect(BlockPos claimed, BlockPos denied, Entity animal) {
        NeoForge.EVENT_BUS.addListener(PlayerInteractEvent.RightClickBlock.class, event -> {
            if (event.getPos().equals(claimed)) {
                event.setCancellationResult(InteractionResult.FAIL);
                event.setCanceled(true);
            } else if (event.getPos().equals(denied)) {
                event.setUseItem(TriState.FALSE);
            }
        });
        NeoForge.EVENT_BUS.addListener(PlayerInteractEvent.EntityInteract.class, event -> {
            if (event.getTarget() == animal) {
                event.setCancellationResult(InteractionResult.FAIL);
                event.setCanceled(true);
            }
        });
    }
}
