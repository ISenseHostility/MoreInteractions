package tech.jarno.more_interactions.interaction;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Uses up durability of the tool a player used for one of this mod's interactions. */
public final class ToolDamage {

    private ToolDamage() {
    }

    /**
     * Damages the tool in {@code hand} by one point, the vanilla way: Unbreaking applies,
     * creative mode players don't lose durability, and the tool breaks when it runs out.
     * A tool that breaks here drops its material like any other (see {@link BrokenToolDrops}).
     */
    public static void damage(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!stack.isEmpty() && stack.isDamageableItem()) {
            stack.hurtAndBreak(1, player, hand);
        }
    }
}
