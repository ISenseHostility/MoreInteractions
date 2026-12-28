package tech.jarno.more_interactions.smoketest;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.common.util.Result;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

/** Smoke test builds only: stands in for a mod that protects land. It starts listening long after More Interactions did. */
final class ClaimMod {

    private ClaimMod() {
    }

    /** Refuses every click on {@code claimed} and {@code animal}, and denies only the use of items on {@code denied}. */
    static void protect(BlockPos claimed, BlockPos denied, Entity animal) {
        PlayerInteractEvent.RightClickBlock.BUS.addListener(event -> {
            if (event.getPos().equals(claimed)) {
                event.setCancellationResult(InteractionResult.FAIL);
                return true;
            }
            if (event.getPos().equals(denied)) {
                event.setUseItem(Result.DENY);
            }
            return false;
        });
        PlayerInteractEvent.EntityInteractSpecific.BUS.addListener(event -> {
            if (event.getTarget() != animal) {
                return false;
            }
            event.setCancellationResult(InteractionResult.FAIL);
            return true;
        });
    }
}
