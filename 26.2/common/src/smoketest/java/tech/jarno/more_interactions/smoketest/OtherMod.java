package tech.jarno.more_interactions.smoketest;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.MagmaBlock;
import net.minecraft.world.level.block.SoulFireBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Function;

/** Smoke test builds only: a few blocks and items that look like they come from another mod. */
public final class OtherMod {

    private static final String NAMESPACE = "smoketest";

    private OtherMod() {
    }

    /** Called while the game registers its own blocks, which works the same on every loader. */
    public static void registerBlocks() {
        block("ruby_bricks", 1.5f);
        block("cracked_ruby_bricks", 1.5f);
        block("topaz_tiles", 1.5f);
        block("topaz_tiles_cracked", 1.5f);
        block("plain_bricks", 1.5f);
        block("ruby_lamp", 1.5f);
        block("cracked_ruby_lamp", 1.5f);
        block("vault_bricks", -1.0f);
        block("cracked_vault_bricks", -1.0f);
        block("ruby_cactus", CactusBlock::new, BlockBehaviour.Properties.of().strength(0.4f));
        block("ruby_berry_bush", SweetBerryBushBlock::new, BlockBehaviour.Properties.of().strength(0.0f).noCollision());
        block("ruby_magma", MagmaBlock::new, BlockBehaviour.Properties.of().strength(0.5f));
        block("ruby_fire", SoulFireBlock::new, BlockBehaviour.Properties.of().strength(0.0f).noCollision());
    }

    /** Called while the game registers its own items. */
    public static void registerItems() {
        item("ruby_bow", BowItem::new);
        item("ruby_fishing_rod", FishingRodItem::new);
        item("ruby", Item::new);
    }

    public static Block block(String path) {
        return BuiltInRegistries.BLOCK.getOptional(id(path)).orElseThrow();
    }

    public static Item item(String path) {
        return BuiltInRegistries.ITEM.getOptional(id(path)).orElseThrow();
    }

    private static void block(String path, float strength) {
        block(path, Block::new, BlockBehaviour.Properties.of().strength(strength));
    }

    private static void block(String path, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, id(path));
        Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
    }

    private static void item(String path, Function<Item.Properties, Item> factory) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id(path));
        Registry.register(BuiltInRegistries.ITEM, key, factory.apply(new Item.Properties().setId(key)));
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(NAMESPACE, path);
    }
}
