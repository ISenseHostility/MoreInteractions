package tech.jarno.more_interactions;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.SwordItem;

/**
 * The mod's tags. Modpacks and other mods can add to them with a datapack:
 * data/more_interactions/tags/items/... and data/more_interactions/tags/entity_types/...
 * <p>
 * The tags decide for every vanilla item and mob, so a datapack can also take them out with "replace": true.
 * Modded swords, shears, pickaxes, sheep and chickens that extend the vanilla classes take part even when
 * they're not in a tag.
 */
public final class ModTags {

    public static final TagKey<Item> IS_SWORD = TagKey.create(Registries.ITEM, MoreInteractions.id("is_sword"));
    public static final TagKey<Item> IS_SHEARS = TagKey.create(Registries.ITEM, MoreInteractions.id("is_shears"));
    public static final TagKey<Item> IS_PICKAXE = TagKey.create(Registries.ITEM, MoreInteractions.id("is_pickaxe"));
    public static final TagKey<Item> GIVES_FOOD_POISONING = TagKey.create(Registries.ITEM, MoreInteractions.id("gives_food_poisoning"));

    public static final TagKey<EntityType<?>> IS_SHEEP = TagKey.create(Registries.ENTITY_TYPE, MoreInteractions.id("is_sheep"));
    public static final TagKey<EntityType<?>> IS_CHICKEN = TagKey.create(Registries.ENTITY_TYPE, MoreInteractions.id("is_chicken"));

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

    public static boolean isSheep(Entity entity) {
        return entity.getType().is(IS_SHEEP) || entity instanceof Sheep && isModded(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()));
    }

    public static boolean isChicken(Entity entity) {
        return entity.getType().is(IS_CHICKEN) || entity instanceof Chicken && isModded(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()));
    }

    /** Whether an item or mob comes from another mod. Vanilla ones are left to the tags alone. */
    private static boolean isModded(ResourceLocation id) {
        return !id.getNamespace().equals(ResourceLocation.DEFAULT_NAMESPACE);
    }
}
