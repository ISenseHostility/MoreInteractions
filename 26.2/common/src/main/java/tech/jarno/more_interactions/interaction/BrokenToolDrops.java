package tech.jarno.more_interactions.interaction;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Repairable;
import tech.jarno.more_interactions.MoreInteractions;

import java.util.Optional;

/** A tool that breaks drops one piece of the material it was made from. */
public final class BrokenToolDrops {

    private BrokenToolDrops() {
    }

    /** Called on the server with a copy of the tool a player just broke. */
    public static void onToolBroken(Player player, ItemStack tool) {
        if (!(player.level() instanceof ServerLevel level) || !MoreInteractions.config().brokenToolDrops.enabled) {
            return;
        }
        // Tools and weapons only: armor, shields and elytra can be repaired too, but they aren't made "of" their material.
        if (!tool.has(DataComponents.TOOL) && !tool.has(DataComponents.WEAPON)) {
            return;
        }

        materialOf(tool).ifPresent(material -> player.spawnAtLocation(level, new ItemStack(material, 1)));
    }

    /** The item a tool is repaired with in an anvil: planks, cobblestone, an ingot, a diamond, ... */
    private static Optional<Holder<Item>> materialOf(ItemStack tool) {
        Repairable repairable = tool.get(DataComponents.REPAIRABLE);
        if (repairable == null) {
            return Optional.empty();
        }
        // The first entry of the material's tag, like oak planks for wooden tools or cobblestone for stone tools.
        return repairable.items().stream().findFirst();
    }
}
