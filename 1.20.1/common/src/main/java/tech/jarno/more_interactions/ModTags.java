package tech.jarno.more_interactions;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.MagmaBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The mod's tags. Modpacks and other mods can add to them with a datapack:
 * data/more_interactions/tags/items/..., data/more_interactions/tags/entity_types/... and data/more_interactions/tags/blocks/...
 * <p>
 * The tags decide for every vanilla item, mob and block, so a datapack can also take them out with "replace": true.
 * Modded swords, shears, pickaxes, sheep, chickens, fires, magma, cacti and berry bushes that extend the vanilla
 * classes take part even when they're not in a tag.
 */
public final class ModTags {

    public static final TagKey<Item> IS_SWORD = TagKey.create(Registries.ITEM, MoreInteractions.id("is_sword"));
    public static final TagKey<Item> IS_SHEARS = TagKey.create(Registries.ITEM, MoreInteractions.id("is_shears"));
    public static final TagKey<Item> IS_PICKAXE = TagKey.create(Registries.ITEM, MoreInteractions.id("is_pickaxe"));
    /** Items that go before a pickaxe when they're in the other hand: clicking bricks uses them instead of cracking the bricks. */
    public static final TagKey<Item> USED_BEFORE_PICKAXE = TagKey.create(Registries.ITEM, MoreInteractions.id("used_before_pickaxe"));
    public static final TagKey<Item> GIVES_FOOD_POISONING = TagKey.create(Registries.ITEM, MoreInteractions.id("gives_food_poisoning"));

    public static final TagKey<EntityType<?>> IS_SHEEP = TagKey.create(Registries.ENTITY_TYPE, MoreInteractions.id("is_sheep"));
    public static final TagKey<EntityType<?>> IS_CHICKEN = TagKey.create(Registries.ENTITY_TYPE, MoreInteractions.id("is_chicken"));

    /** Blocks that set you on fire when you punch them. A block with a "lit" state, like a campfire, only while it's lit. */
    public static final TagKey<Block> BURNS_WHEN_PUNCHED = TagKey.create(Registries.BLOCK, MoreInteractions.id("burns_when_punched"));
    /** Blocks that hurt when you punch them. */
    public static final TagKey<Block> HURTS_WHEN_PUNCHED = TagKey.create(Registries.BLOCK, MoreInteractions.id("hurts_when_punched"));

    private ModTags() {
    }

    public static boolean isSword(ItemStack stack) {
        return stack.is(IS_SWORD) || stack.getItem() instanceof SwordItem && isModded(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    public static boolean isShears(ItemStack stack) {
        return stack.is(IS_SHEARS) || stack.getItem() instanceof ShearsItem && isModded(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    public static boolean isPickaxe(ItemStack stack) {
        return stack.is(IS_PICKAXE) || stack.getItem() instanceof PickaxeItem && isModded(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    /**
     * Whether an item in the other hand goes before a pickaxe. Besides the tag, that's every item from another mod that's
     * held to use it, like a shield, bow or crossbow, and every modded fishing rod. Food and drinks only count while
     * the player can eat or drink them, which isn't decided here.
     */
    public static boolean isUsedBeforePickaxe(ItemStack stack) {
        return stack.is(USED_BEFORE_PICKAXE)
                || (isHeldToUse(stack) || stack.getItem() instanceof FishingRodItem) && isModded(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    private static boolean isHeldToUse(ItemStack stack) {
        UseAnim animation = stack.getUseAnimation();
        return animation != UseAnim.NONE && animation != UseAnim.EAT && animation != UseAnim.DRINK;
    }

    public static boolean isSheep(Entity entity) {
        return entity.getType().is(IS_SHEEP) || entity instanceof Sheep && isModded(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()));
    }

    public static boolean isChicken(Entity entity) {
        return entity.getType().is(IS_CHICKEN) || entity instanceof Chicken && isModded(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()));
    }

    /** Whether punching a block burns. Besides the tag, that's every fire and magma block from another mod. */
    public static boolean burnsWhenPunched(BlockState state) {
        return state.is(BURNS_WHEN_PUNCHED)
                || (state.getBlock() instanceof BaseFireBlock || state.getBlock() instanceof MagmaBlock) && isModded(BuiltInRegistries.BLOCK.getKey(state.getBlock()));
    }

    /** Whether punching a block hurts. Besides the tag, that's every cactus and sweet berry bush from another mod. */
    public static boolean hurtsWhenPunched(BlockState state) {
        return state.is(HURTS_WHEN_PUNCHED)
                || (state.getBlock() instanceof CactusBlock || state.getBlock() instanceof SweetBerryBushBlock) && isModded(BuiltInRegistries.BLOCK.getKey(state.getBlock()));
    }

    /** Whether an item, mob or block comes from another mod. Vanilla ones are left to the tags alone. */
    private static boolean isModded(ResourceLocation id) {
        return !id.getNamespace().equals(ResourceLocation.DEFAULT_NAMESPACE);
    }
}
