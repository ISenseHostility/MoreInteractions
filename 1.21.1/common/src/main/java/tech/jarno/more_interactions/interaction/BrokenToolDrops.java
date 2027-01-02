package tech.jarno.more_interactions.interaction;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.crafting.Ingredient;
import tech.jarno.more_interactions.MoreInteractions;
import tech.jarno.more_interactions.MoreInteractionsConfig;

import java.util.List;
import java.util.Map;

/**
 * A tool that breaks drops one piece of the material it was made from, or what brokenToolDrops.overrides
 * puts in its place. With brokenToolDrops.armor on, so does armor. Anything else that wears out, like a fishing
 * rod or a shield, only drops something when it has an override of its own.
 */
public final class BrokenToolDrops {

    private static final PairSetting<Item> OVERRIDES =
            new PairSetting<>("brokenToolDrops.overrides", "<material or tool> -> <item>", "item", BuiltInRegistries.ITEM);

    private BrokenToolDrops() {
    }

    /** Called on the server with a copy of the tool or armor a player just broke. */
    public static void onToolBroken(Player player, ItemStack tool) {
        MoreInteractionsConfig.BrokenToolDrops config = MoreInteractions.config().brokenToolDrops;
        if (player.level().isClientSide() || !config.enabled) {
            return;
        }
        // Tools and weapons, and armor if it's turned on. Shields can be repaired too, but they aren't made "of" their
        // material: like fishing rods and bows, they only drop what an override of their own says.
        Ingredient material;
        if (tool.getItem() instanceof TieredItem tieredItem) {
            material = tieredItem.getTier().getRepairIngredient();
        } else if (tool.getItem() instanceof ArmorItem armorItem) {
            if (!config.armor) {
                return;
            }
            material = armorItem.getMaterial().value().repairIngredient().get();
        } else if (tool.is(Items.SHEARS)) {
            // Nothing repairs shears in an anvil, but they're made of iron.
            material = Ingredient.of(Items.IRON_INGOT);
        } else if (OVERRIDES.pairs(config.overrides).containsKey(tool.getItem())) {
            material = Ingredient.EMPTY;
        } else {
            return;
        }
        if (config.chance < 100 && player.getRandom().nextInt(100) >= config.chance) {
            return;
        }

        ItemStack drop = dropFor(tool, firstItemOf(material), config.overrides);
        if (!drop.isEmpty()) {
            player.spawnAtLocation(drop);
        }
    }

    /**
     * Reads the brokenToolDrops.overrides setting when the server starts, so mistakes in it are logged right away
     * instead of when the first tool breaks.
     */
    public static void loadOverrides() {
        OVERRIDES.pairs(MoreInteractions.config().brokenToolDrops.overrides);
    }

    /** What {@code broken} drops: its own override, else its material's override, else one piece of its material. */
    private static ItemStack dropFor(ItemStack broken, Item material, List<String> overrides) {
        Map<Item, Item> replaced = OVERRIDES.pairs(overrides);
        Item own = replaced.get(broken.getItem());
        if (own != null) {
            return new ItemStack(own);
        }
        // Always a fresh stack: the ingredient's own stacks are shared and must never end up in the world.
        return new ItemStack(replaced.getOrDefault(material, material));
    }

    /** The first item of a repair material, like oak planks for wooden tools or cobblestone for stone tools, or air. */
    private static Item firstItemOf(Ingredient material) {
        ItemStack[] items = material.getItems();
        return items.length == 0 ? Items.AIR : items[0].getItem();
    }
}
