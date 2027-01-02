package tech.jarno.more_interactions;

import net.blay09.mods.balm.platform.config.reflection.Comment;
import net.blay09.mods.balm.platform.config.reflection.Config;
import net.blay09.mods.balm.platform.config.reflection.NestedType;
import net.blay09.mods.balm.platform.config.reflection.Synced;
import tech.jarno.more_interactions.interaction.FoodPoisoningSeverity;

import java.util.ArrayList;
import java.util.List;

/**
 * The mod's settings, saved to config/more_interactions-common.toml (on NeoForge: more_interactions-local.toml).
 * <p>
 * Every interaction has its own section. Damage is in half hearts (health points),
 * durations are in seconds. Settings marked {@link Synced} are sent from the server
 * to every client, so both sides agree on what a click does.
 */
@Config(MoreInteractions.MOD_ID)
public class MoreInteractionsConfig {

    @Comment("Right-click a sheep with a sword to shear it. It works, but the sheep won't thank you.")
    public ShearWithSword shearWithSword = new ShearWithSword();

    @Comment("Right-click a chicken with shears to pluck a feather.")
    public PluckFeathers pluckFeathers = new PluckFeathers();

    @Comment("Eating raw meat or fish (the more_interactions:gives_food_poisoning item tag) can give you food poisoning.")
    public FoodPoisoning foodPoisoning = new FoodPoisoning();

    @Comment("Squids hunt baby turtles and attack the boats of players who sail over them.")
    public Squids squids = new Squids();

    @Comment("Punching something hot with your bare hand sets you on fire: fire, a lit campfire or magma (the more_interactions:burns_when_punched block tag).")
    public TouchFire touchFire = new TouchFire();

    @Comment("Punching something prickly with your bare hand hurts: a cactus, a sweet berry bush, pointed dripstone, a sulfur spike or an icicle (the more_interactions:hurts_when_punched block tag).")
    public TouchCactus touchCactus = new TouchCactus();

    @Comment("A tool that breaks drops one piece of the material it was made from. Armor can too.")
    public BrokenToolDrops brokenToolDrops = new BrokenToolDrops();

    @Comment("Right-click bricks with a pickaxe to crack them. With a block, torch, food you can eat, a drink, or anything in the more_interactions:used_before_pickaxe item tag (like a shield) in your other hand, sneak to crack instead of using that.")
    public CrackBricks crackBricks = new CrackBricks();

    public static class ShearWithSword {
        @Synced
        @Comment("Lets swords (the more_interactions:is_sword item tag) shear sheep (the more_interactions:is_sheep entity tag).")
        public boolean enabled = true;

        @Comment("Damage done to the sheep while shearing it, in half hearts.")
        public float damage = 1.0f;
    }

    public static class PluckFeathers {
        @Synced
        @Comment("Lets shears (the more_interactions:is_shears item tag) pluck feathers from chickens (the more_interactions:is_chicken entity tag).")
        public boolean enabled = true;

        @Comment("Damage done to the chicken by plucking a feather, in half hearts.")
        public float damage = 1.0f;

        @Comment("How long a plucked chicken needs to grow its feather back before it can be plucked again, in seconds.")
        public int regrowSeconds = 60;
    }

    public static class FoodPoisoning {
        @Comment("Enables food poisoning.")
        public boolean enabled = true;

        @Comment("The chance to get food poisoning from one piece of raw food, in percent (0 to 100).")
        public int chance = 50;

        @Comment("How long food poisoning lasts, in seconds.")
        public int durationSeconds = 20;

        @Comment("How bad food poisoning is: WEAK, MILD or SEVERE (Hunger I, II or III). AUTO follows the difficulty: none on Peaceful, WEAK on Easy, MILD on Normal and SEVERE on Hard.")
        public FoodPoisoningSeverity severity = FoodPoisoningSeverity.AUTO;

        @Comment("Shows a message above the hotbar when food poisoning hits, so it isn't mistaken for the Hunger that raw chicken and rotten flesh give by themselves.")
        public boolean message = true;

        @Comment("Plays a sound when food poisoning hits.")
        public boolean sound = true;
    }

    public static class Squids {
        @Comment("Squids hunt baby turtles in the water. Never happens on Peaceful.")
        public boolean attackBabyTurtles = true;

        @Comment("Squids attack the boats of players sailing over them. Boats on land or ice are left alone. Never happens on Peaceful.")
        public boolean attackBoats = true;

        @Comment("Damage done by one squid bite, in half hearts. A boat breaks when it takes more than 4 damage in a short time.")
        public float damage = 3.0f;

        @Comment("Squid bites can break a boat. When false, or when the mobGriefing game rule is off, bites only rock the boat.")
        public boolean breakBoats = true;

        @Comment("Squid bites can also break a boat or raft with a chest, which spills its cargo into the water. Needs breakBoats.")
        public boolean breakChestBoats = false;
    }

    public static class TouchFire {
        @Comment("Enables getting burned by punching something hot.")
        public boolean enabled = true;

        @Comment("How long you burn after punching something hot, in seconds.")
        public int burnSeconds = 4;
    }

    public static class TouchCactus {
        @Comment("Enables getting hurt by punching something prickly.")
        public boolean enabled = true;

        @Comment("Damage taken from punching something prickly, in half hearts.")
        public float damage = 2.0f;
    }

    public static class BrokenToolDrops {
        @Comment("Enables material drops from broken tools. Uses the tool's repair material: planks, cobblestone, copper, iron, gold or diamond (netherite: see overrides).")
        public boolean enabled = true;

        @Comment("The chance that a broken tool drops anything, in percent (0 to 100).")
        public int chance = 100;

        @Comment("Broken armor drops its material too: leather, an iron or gold ingot, a diamond, a turtle scute, ...")
        public boolean armor = false;

        @NestedType(String.class)
        @Comment("What drops instead of the material, as \"<material or tool> -> <item>\". A tool's own entry wins over its material's, and \"-> minecraft:air\" drops nothing. Things without a material, like a fishing rod or a shield, drop something only with an entry of their own.")
        public List<String> overrides = new ArrayList<>(List.of(
                "minecraft:netherite_ingot -> minecraft:netherite_scrap"
        ));
    }

    public static class CrackBricks {
        @Synced
        @Comment("Lets pickaxes (the more_interactions:is_pickaxe item tag) crack bricks.")
        public boolean enabled = true;

        @Synced
        @Comment("Bricks and tiles from other mods crack too, when their mod has a cracked version of them (named like cracked_ruby_bricks for ruby_bricks). The bricks list goes first: an entry that turns a block into itself keeps it whole.")
        public boolean moddedBricks = true;

        @Synced
        @NestedType(String.class)
        @Comment("Which blocks can be cracked, and what they turn into, as \"<block> -> <cracked block>\".")
        public List<String> bricks = new ArrayList<>(List.of(
                "minecraft:stone_bricks -> minecraft:cracked_stone_bricks",
                "minecraft:infested_stone_bricks -> minecraft:infested_cracked_stone_bricks",
                "minecraft:nether_bricks -> minecraft:cracked_nether_bricks",
                "minecraft:polished_blackstone_bricks -> minecraft:cracked_polished_blackstone_bricks",
                "minecraft:deepslate_bricks -> minecraft:cracked_deepslate_bricks",
                "minecraft:deepslate_tiles -> minecraft:cracked_deepslate_tiles"
        ));
    }
}
