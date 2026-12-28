package tech.jarno.more_interactions.smoketest;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;

/** Smoke test builds only: stands in for a mod that protects land. It starts listening long after More Interactions did. */
final class ClaimMod {

    private ClaimMod() {
    }

    /** Refuses every click on {@code claimed} and {@code animal}, and on {@code denied} too: Fabric knows only one way to do that. */
    static void protect(BlockPos claimed, BlockPos denied, Entity animal) {
        UseBlockCallback.EVENT.register((player, level, hand, hit) ->
                hit.getBlockPos().equals(claimed) || hit.getBlockPos().equals(denied) ? InteractionResult.FAIL : InteractionResult.PASS);
        UseEntityCallback.EVENT.register((player, level, hand, entity, hit) ->
                entity == animal ? InteractionResult.FAIL : InteractionResult.PASS);
    }
}
