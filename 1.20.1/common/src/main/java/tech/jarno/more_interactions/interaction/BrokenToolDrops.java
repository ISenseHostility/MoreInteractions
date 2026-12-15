package tech.jarno.more_interactions.interaction;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.crafting.Ingredient;
import tech.jarno.more_interactions.MoreInteractions;

/** A tool that breaks drops one piece of the material it was made from. */
public final class BrokenToolDrops {

    private BrokenToolDrops() {
    }

    /** Called on the server with a copy of the tool a player just broke. */
    public static void onToolBroken(Player player, ItemStack tool) {
        if (player.level().isClientSide() || !MoreInteractions.config().brokenToolDrops.enabled) {
            return;
        }
        if (!(tool.getItem() instanceof TieredItem tieredItem)) {
            return;
        }

        Ingredient repairMaterial = tieredItem.getTier().getRepairIngredient();
        ItemStack[] materials = repairMaterial.getItems();
        if (materials.length == 0 || materials[0].isEmpty()) {
            return;
        }

        // Always a fresh stack: the ingredient's own stacks are shared and must never end up in the world.
        player.spawnAtLocation(materials[0].copyWithCount(1));
    }
}
