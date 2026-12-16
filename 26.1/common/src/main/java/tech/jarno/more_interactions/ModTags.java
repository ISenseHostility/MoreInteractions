package tech.jarno.more_interactions;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;

/**
 * The mod's tags. Modpacks and other mods can add to them with a datapack:
 * data/more_interactions/tags/item/... and data/more_interactions/tags/entity_type/...
 * <p>
 * Since Minecraft 1.21.5 swords and pickaxes are no longer item classes of their own: modded ones
 * are recognised by the vanilla minecraft:swords and minecraft:pickaxes tags they join.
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
        return stack.is(ItemTags.SWORDS) || stack.is(IS_SWORD);
    }

    public static boolean isShears(ItemStack stack) {
        return stack.getItem() instanceof ShearsItem || stack.is(IS_SHEARS);
    }

    public static boolean isPickaxe(ItemStack stack) {
        return stack.is(ItemTags.PICKAXES) || stack.is(IS_PICKAXE);
    }

    public static boolean isSheep(Entity entity) {
        return entity instanceof Sheep || entity.typeHolder().is(IS_SHEEP);
    }

    public static boolean isChicken(Entity entity) {
        return entity instanceof Chicken || entity.typeHolder().is(IS_CHICKEN);
    }
}
