package tech.jarno.more_interactions.interaction;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Shearable;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.LeadItem;
import net.minecraft.world.item.NameTagItem;
import net.minecraft.world.item.component.Consumable;
import tech.jarno.more_interactions.ModTags;

/**
 * The game tries the main hand first, so a tool in the main hand would take every click on bricks or animals
 * away from the item in the off hand. When that item has a use of its own there (a torch or block to place, a shield to raise,
 * food to eat, shears, a lead, name tag, dye or food for the animal), the interaction steps aside and lets vanilla use it, as if the
 * tool did nothing. Sneaking uses the tool anyway.
 */
final class OtherHand {

    private OtherHand() {
    }

    /** Whether a click on a block with the tool in {@code hand} is left to the item in the off hand: a block, food or a drink, anything in the used_before_pickaxe tag, or a modded shield, bow or the like. */
    static boolean usedOnBlock(Player player, InteractionHand hand) {
        if (!yieldsTo(player, hand)) {
            return false;
        }
        ItemStack other = player.getOffhandItem();
        return other.getItem() instanceof BlockItem || ModTags.isUsedBeforePickaxe(other) || canEatOrDrink(player, other);
    }

    /** Whether a click on {@code target} with the tool in {@code hand} is left to the item in the off hand. */
    static boolean usedOn(Player player, InteractionHand hand, Entity target) {
        if (!yieldsTo(player, hand)) {
            return false;
        }
        ItemStack other = player.getOffhandItem();
        Item item = other.getItem();
        return ModTags.isShears(other) && target instanceof Shearable
                || item instanceof LeadItem
                || item instanceof NameTagItem && other.has(DataComponents.CUSTOM_NAME)
                || item instanceof DyeItem && target instanceof Sheep
                || target instanceof Animal animal && animal.isFood(other);
    }

    /**
     * Whether a click on {@code target} with the tool in {@code hand} is left to its lead, which vanilla handles before
     * anything else: a click lets go of an animal the player leads, and shears cut any lead tied to an animal.
     * Sneaking uses the tool anyway.
     */
    static boolean usedOnLead(Player player, InteractionHand hand, Entity target) {
        if (player.isSecondaryUseActive()) {
            return false;
        }
        if (player.getItemInHand(hand).is(Items.SHEARS) && !Leashable.leashableLeashedTo(target).isEmpty()) {
            return true;
        }
        Entity holder = target instanceof Leashable leashable ? leashable.getLeashHolder() : null;
        return holder != null && (holder == player || player.getItemInHand(hand).is(Items.SHEARS));
    }

    /** Food the player can eat right now (most food needs an empty spot in the hunger bar), or a drink. */
    private static boolean canEatOrDrink(Player player, ItemStack item) {
        Consumable consumable = item.get(DataComponents.CONSUMABLE);
        return consumable != null && consumable.canConsume(player, item);
    }

    private static boolean yieldsTo(Player player, InteractionHand hand) {
        return hand == InteractionHand.MAIN_HAND && !player.isSecondaryUseActive();
    }
}
