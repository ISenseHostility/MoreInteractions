package tech.jarno.more_interactions;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.MagmaBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The mod's tags. Modpacks and other mods can add to them with a datapack:
 * data/more_interactions/tags/item/..., data/more_interactions/tags/entity_type/... and data/more_interactions/tags/block/...
 * <p>
 * The tags decide for every vanilla item, mob and block, so a datapack can also take them out with "replace": true.
 * Modded shears, sheep, chickens, fires, magma, cacti and berry bushes that extend the vanilla classes take part
 * even when they're not in a tag.
 * Since Minecraft 1.21.5 swords and pickaxes are no longer item classes of their own: modded ones are recognised
 * by the vanilla minecraft:swords and minecraft:pickaxes tags, which is_sword and is_pickaxe include.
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
        return stack.is(IS_SWORD);
    }

    public static boolean isShears(ItemStack stack) {
        return stack.is(IS_SHEARS) || stack.getItem() instanceof ShearsItem && isModded(stack.typeHolder());
    }

    public static boolean isPickaxe(ItemStack stack) {
        return stack.is(IS_PICKAXE);
    }

    /**
     * Whether an item in the other hand goes before a pickaxe. Besides the tag, that's every item from another mod that's
     * held to use it, like a shield, bow or crossbow, and every modded fishing rod. Food and drinks only count while
     * the player can eat or drink them, which isn't decided here.
     */
    public static boolean isUsedBeforePickaxe(ItemStack stack) {
        return stack.is(USED_BEFORE_PICKAXE)
                || (isHeldToUse(stack) || stack.getItem() instanceof FishingRodItem) && isModded(stack.typeHolder());
    }

    private static boolean isHeldToUse(ItemStack stack) {
        ItemUseAnimation animation = stack.getUseAnimation();
        return animation != ItemUseAnimation.NONE && animation != ItemUseAnimation.EAT && animation != ItemUseAnimation.DRINK;
    }

    public static boolean isSheep(Entity entity) {
        return entity.typeHolder().is(IS_SHEEP) || entity instanceof Sheep && isModded(entity.typeHolder());
    }

    public static boolean isChicken(Entity entity) {
        return entity.typeHolder().is(IS_CHICKEN) || entity instanceof Chicken && isModded(entity.typeHolder());
    }

    /** Whether punching a block burns. Besides the tag, that's every fire and magma block from another mod. */
    public static boolean burnsWhenPunched(BlockState state) {
        return state.is(BURNS_WHEN_PUNCHED)
                || (state.getBlock() instanceof BaseFireBlock || state.getBlock() instanceof MagmaBlock) && isModded(state.typeHolder());
    }

    /** Whether punching a block hurts. Besides the tag, that's every cactus and sweet berry bush from another mod. */
    public static boolean hurtsWhenPunched(BlockState state) {
        return state.is(HURTS_WHEN_PUNCHED)
                || (state.getBlock() instanceof CactusBlock || state.getBlock() instanceof SweetBerryBushBlock) && isModded(state.typeHolder());
    }

    /** Whether an item, mob or block comes from another mod. Vanilla ones are left to the tags alone. */
    private static boolean isModded(Holder<?> holder) {
        return holder.unwrapKey().map(key -> !key.identifier().getNamespace().equals(Identifier.DEFAULT_NAMESPACE)).orElse(true);
    }
}
