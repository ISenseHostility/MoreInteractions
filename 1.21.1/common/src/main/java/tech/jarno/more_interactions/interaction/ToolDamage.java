package tech.jarno.more_interactions.interaction;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Uses up durability of the tool a player used for one of this mod's interactions. */
public final class ToolDamage {

    private static final ThreadLocal<Boolean> DAMAGING_TOOL = ThreadLocal.withInitial(() -> false);

    private ToolDamage() {
    }

    /**
     * Damages the tool in {@code hand} by one point, the vanilla way: Unbreaking applies,
     * creative mode players don't lose durability, and the tool breaks when it runs out.
     * A tool that breaks here still drops its material (see {@link BrokenToolDrops}).
     */
    public static void damage(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.isEmpty() || !stack.isDamageableItem()) {
            return;
        }

        ItemStack before = stack.copy();
        DAMAGING_TOOL.set(true);
        try {
            stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
        } finally {
            DAMAGING_TOOL.set(false);
        }

        if (stack.isEmpty()) {
            BrokenToolDrops.onToolBroken(player, before);
        }
    }

    /**
     * True while {@link #damage} is running. Loader hooks that report broken tools skip
     * those breaks, because {@link #damage} already handles them itself.
     */
    public static boolean isDamagingTool() {
        return DAMAGING_TOOL.get();
    }
}
