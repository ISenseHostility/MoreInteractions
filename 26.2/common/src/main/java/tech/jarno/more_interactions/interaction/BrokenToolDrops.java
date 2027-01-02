package tech.jarno.more_interactions.interaction;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Repairable;
import net.minecraft.world.item.equipment.Equippable;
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

    /** A copy of the tool or armor a player is damaging right now, taken when the hit may break it. */
    private static final ThreadLocal<ItemStack> BREAKING = ThreadLocal.withInitial(() -> ItemStack.EMPTY);

    private BrokenToolDrops() {
    }

    /** Keeps {@code copy}, the tool or armor a player may break with the hit that's being dealt. */
    public static void rememberTool(ItemStack copy) {
        BREAKING.set(copy);
    }

    /** The hit is over. */
    public static void forgetTool() {
        BREAKING.remove();
    }

    /** What just broke: the copy taken before the hit, or else a fresh stack of {@code item}. */
    public static ItemStack brokenTool(Item item) {
        ItemStack copy = BREAKING.get();
        return copy.is(item) ? copy : new ItemStack(item);
    }

    /** Called on the server with a copy of the tool or armor a player just broke. */
    public static void onToolBroken(Player player, ItemStack tool) {
        MoreInteractionsConfig.BrokenToolDrops config = MoreInteractions.config().brokenToolDrops;
        if (!(player.level() instanceof ServerLevel level) || !config.enabled) {
            return;
        }
        // Tools and weapons, and armor if it's turned on. Shields can be repaired too, but they aren't made "of" their
        // material: like fishing rods and bows, they only drop what an override of their own says.
        boolean isTool = tool.has(DataComponents.TOOL) || tool.has(DataComponents.WEAPON);
        boolean drops = isTool || (isArmor(tool) ? config.armor : OVERRIDES.pairs(config.overrides).containsKey(tool.getItem()));
        if (!drops) {
            return;
        }
        if (config.chance < 100 && player.getRandom().nextInt(100) >= config.chance) {
            return;
        }

        ItemStack drop = dropFor(tool, config.overrides);
        if (!drop.isEmpty()) {
            player.spawnAtLocation(level, drop);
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
    private static ItemStack dropFor(ItemStack broken, List<String> overrides) {
        Map<Item, Item> replaced = OVERRIDES.pairs(overrides);
        Item own = replaced.get(broken.getItem());
        if (own != null) {
            return new ItemStack(own);
        }
        Item material = materialOf(broken);
        return new ItemStack(replaced.getOrDefault(material, material));
    }

    /** The item {@code broken} is repaired with in an anvil (planks, cobblestone, an ingot, a diamond, ...), or air. */
    private static Item materialOf(ItemStack broken) {
        Repairable repairable = broken.get(DataComponents.REPAIRABLE);
        if (repairable == null) {
            // Nothing repairs shears in an anvil, but they're made of iron.
            return broken.is(Items.SHEARS) ? Items.IRON_INGOT : Items.AIR;
        }
        // The first entry of the material's tag, like oak planks for wooden tools or cobblestone for stone tools.
        return repairable.items().stream().findFirst().map(Holder::value).orElse(Items.AIR);
    }

    /** Helmets, chestplates, leggings and boots: worn in an armor slot. */
    private static boolean isArmor(ItemStack stack) {
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        return equippable != null && equippable.slot().isArmor();
    }
}
