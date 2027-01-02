package tech.jarno.more_interactions.smoketest;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.blay09.mods.balm.Balm;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerLoadedPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.animal.turtle.Turtle;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Repairable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tech.jarno.more_interactions.ModTags;
import tech.jarno.more_interactions.MoreInteractions;
import tech.jarno.more_interactions.MoreInteractionsConfig;
import tech.jarno.more_interactions.interaction.BrickCracking;
import tech.jarno.more_interactions.interaction.BrokenToolDrops;
import tech.jarno.more_interactions.interaction.FoodPoisoning;
import tech.jarno.more_interactions.squid.SquidHunting;

import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;

/**
 * A self-test for development builds made with {@code -Psmoketest}; release builds don't contain it.
 * <p>
 * It runs on a dedicated server (a flat world, difficulty Easy or harder, spawn protection off). A mock player
 * tries every interaction through the server's own packet handling, so the loader hooks run just like they do
 * for a real player. Every check is logged as "[smoketest] PASS ..." or "[smoketest] FAIL ...", then the server
 * stops. The test changes the world and the config (foodPoisoning.chance 100, squids.damage 10): use a throwaway server.
 * Packets the server sends the mock player are kept, so the test can see messages, sounds and particles.
 */
public final class SmokeTest {

    private static final Logger LOG = LoggerFactory.getLogger("More Interactions smoke test");

    /**
     * The sailors board their boats once those float: a boat with a player in it is moved by that player's client,
     * which the mock players don't have, so it would hang in the air just above the water.
     */
    private static final int BOARD_AT = 40;
    /** The clicks wait until the mock player's spawn invulnerability (3 seconds) is over. */
    private static final int CLICKS_AT = 80;
    /** A plucked chicken's hurt time (10 ticks) is over by then, so only its regrowing feather stops a second pluck. */
    private static final int PLUCK_AGAIN_AT = CLICKS_AT + 15;
    /** The player's hurt time from the cactus (10 ticks) is over by then. */
    private static final int BERRY_BUSH_AT = CLICKS_AT + 13;
    private static final int EAT_AT = CLICKS_AT + 20;
    /** Raw beef takes 32 ticks to eat. */
    private static final int EAT_CHECK_AT = EAT_AT + 45;
    private static final int SQUID_CHECK_AT = 600;

    private static SmokeTest instance;

    private final MinecraftServer server;
    private int tick;
    private int sequence;
    private int passed;
    private int failed;
    private boolean done;

    private ServerLevel level;
    private BlockPos base;
    private ServerPlayer player;
    /** What the server sent the player, since the last {@link #forgetPackets}. */
    private EmbeddedChannel channel;
    private EmbeddedChannel lastChannel;
    private Sheep sheep;
    private Sheep secondSheep;
    private Sheep hungrySheep;
    private Sheep calmSheep;
    private Sheep neatSheep;
    private Mob chicken;
    private Mob calmChicken;
    private Mob pig;
    private Sheep ledSheep;
    private Mob ledChicken;
    private BlockPos bricks;
    private BlockPos lowBricks;
    private BlockPos goodBricks;
    private BlockPos badBricks;
    private BlockPos framedBricks;
    private BlockPos claimedBricks;
    private BlockPos deniedBricks;
    private BlockPos cactus;
    private BlockPos fire;
    private BlockPos litCampfire;
    private BlockPos unlitCampfire;
    private BlockPos magma;
    private BlockPos berryBush;
    private Turtle turtle;
    private AbstractBoat boat;
    private float boatDamage;
    private AbstractBoat chestBoat;
    private float chestBoatDamage;
    private Mob scaredSquid;
    private ServerPlayer scaredSailor;
    private AbstractBoat scaredBoat;
    private float scaredBoatDamage;
    private AbstractBoat iceBoat;
    private float iceBoatDamage;
    private Mob iceSquid;
    private ServerPlayer skater;
    private final Map<ServerPlayer, AbstractBoat> sailors = new LinkedHashMap<>();
    private Turtle glassTurtle;
    private Mob glassSquid;
    private boolean glassTurtleHunted;
    private Mob shoreSquid;
    private Turtle beachTurtle;
    private boolean beachTurtleHunted;

    private SmokeTest(MinecraftServer server) {
        this.server = server;
    }

    public static void tick(MinecraftServer server) {
        if (instance == null) {
            instance = new SmokeTest(server);
        }
        if (!instance.done) {
            try {
                instance.step();
            } catch (Throwable t) {
                LOG.error("[smoketest] FAIL the test crashed", t);
                instance.failed++;
                instance.finish();
            }
        }
    }

    private void step() {
        tick++;
        if (tick == 1) {
            setUp();
        }
        // A real player is ticked by its connection; the mock player's connection never ticks.
        if (player != null) {
            player.doTick();
        }
        if (boat != null) {
            boatDamage = Math.max(boatDamage, boat.getDamage());
            chestBoatDamage = Math.max(chestBoatDamage, chestBoat.getDamage());
            scaredBoatDamage = Math.max(scaredBoatDamage, scaredBoat.getDamage());
            iceBoatDamage = Math.max(iceBoatDamage, iceBoat.getDamage());
            glassTurtleHunted |= glassSquid.getTarget() == glassTurtle && glassSquid.distanceToSqr(glassTurtle) < 2.5;
            beachTurtleHunted |= shoreSquid.getTarget() == beachTurtle;
            // The sailor keeps poking this squid, so it should keep fleeing instead of biting.
            scaredSquid.setLastHurtByMob(scaredSailor);
        }

        if (tick == BOARD_AT) {
            boardBoats();
        } else if (tick == CLICKS_AT) {
            testSwordShearing();
            testFeatherPlucking();
            testBrickCracking();
            testOtherHand();
            testFoodInOtherHand();
            testLeads();
            testBrokenToolDrops();
            testBrokenToolSettings();
            testNoDamage();
            testBadBricksEntry();
            testOtherMods();
            testMobGriefing();
            testPeaceful();
            testClaims();
        } else if (tick == CLICKS_AT + 1) {
            testTouchCactus();
        } else if (tick == CLICKS_AT + 2) {
            testTouchFire();
        } else if (tick == BERRY_BUSH_AT) {
            testTouchBerryBush();
            testTouchSpikes();
            testTouchOtherMods();
        } else if (tick == PLUCK_AGAIN_AT) {
            testPluckingAgain();
        } else if (tick == EAT_AT) {
            startEating();
        } else if (tick == EAT_CHECK_AT) {
            checkFoodPoisoning();
        } else if (tick == SQUID_CHECK_AT) {
            checkSquids();
            finish();
        }
    }

    private void setUp() {
        level = server.overworld();
        LOG.info("[smoketest] Starting");
        // Keeps the test area loaded and ticking without a real player nearby.
        for (int chunkX = -1; chunkX <= 15; chunkX++) {
            for (int chunkZ = -1; chunkZ <= 1; chunkZ++) {
                level.setChunkForced(chunkX, chunkZ, true);
            }
        }
        base = new BlockPos(8, level.getHeight(Heightmap.Types.MOTION_BLOCKING, 8, 8), 8);

        // NeoForge calls common configs "local" from 26.3 on, so Balm names the file after that there.
        Path config = server.getServerDirectory().resolve("config");
        check("the config file was written", Files.isRegularFile(config.resolve("more_interactions-common.toml"))
                || Files.isRegularFile(config.resolve("more_interactions-local.toml")));
        check("is_sword has the vanilla swords", new ItemStack(Items.DIAMOND_SWORD).is(ModTags.IS_SWORD));
        check("is_shears has shears", new ItemStack(Items.SHEARS).is(ModTags.IS_SHEARS));
        check("is_pickaxe has the vanilla pickaxes", new ItemStack(Items.WOODEN_PICKAXE).is(ModTags.IS_PICKAXE));
        check("gives_food_poisoning has raw beef", new ItemStack(Items.BEEF).is(ModTags.GIVES_FOOD_POISONING));
        check("gives_food_poisoning leaves cooked beef out", !new ItemStack(Items.COOKED_BEEF).is(ModTags.GIVES_FOOD_POISONING));
        check("gives_food_poisoning has tropical fish", new ItemStack(Items.TROPICAL_FISH).is(ModTags.GIVES_FOOD_POISONING));
        check("raw chicken's own 30% chance of Hunger is seen", Math.abs(FoodPoisoning.hungerChanceOf(new ItemStack(Items.CHICKEN)) - 0.3) < 1.0E-6);
        check("raw beef has no Hunger of its own", FoodPoisoning.hungerChanceOf(new ItemStack(Items.BEEF)) == 0.0);
        check("is_sheep has sheep", EntityTypes.SHEEP.builtInRegistryHolder().is(ModTags.IS_SHEEP));
        check("is_chicken has chickens", EntityTypes.CHICKEN.builtInRegistryHolder().is(ModTags.IS_CHICKEN));

        // The click tests: the player in the middle, the animals and blocks around them.
        player = spawnPlayer("SmokeTester", Vec3.atBottomCenterOf(base));
        channel = lastChannel;
        sheep = spawnStill(EntityTypes.SHEEP, base.east(2));
        secondSheep = spawnStill(EntityTypes.SHEEP, base.south(2));
        hungrySheep = spawnStill(EntityTypes.SHEEP, base.offset(2, 0, 2));
        neatSheep = spawnStill(EntityTypes.SHEEP, base.offset(-2, 0, -2));
        chicken = spawnStill(EntityTypes.CHICKEN, base.west(2));
        calmSheep = spawnStill(EntityTypes.SHEEP, base.offset(-2, 0, 2));
        calmChicken = spawnStill(EntityTypes.CHICKEN, base.offset(2, 0, -2));
        pig = spawnStill(EntityTypes.PIG, base.north(2));
        ledSheep = spawnStill(EntityTypes.SHEEP, base.east(3));
        ledChicken = spawnStill(EntityTypes.CHICKEN, base.south(3));
        bricks = base.offset(1, 0, -1);
        level.setBlockAndUpdate(bricks, Blocks.STONE_BRICKS.defaultBlockState());
        lowBricks = base.offset(-1, 0, -1);
        level.setBlockAndUpdate(lowBricks, Blocks.STONE_BRICKS.defaultBlockState());
        goodBricks = base.offset(-1, 0, 1);
        level.setBlockAndUpdate(goodBricks, Blocks.DEEPSLATE_BRICKS.defaultBlockState());
        badBricks = base.offset(1, 0, 1);
        level.setBlockAndUpdate(badBricks, Blocks.MOSSY_STONE_BRICKS.defaultBlockState());
        framedBricks = base.offset(0, 0, 4);
        level.setBlockAndUpdate(framedBricks, Blocks.STONE_BRICKS.defaultBlockState());
        claimedBricks = base.offset(1, 0, -3);
        level.setBlockAndUpdate(claimedBricks, Blocks.STONE_BRICKS.defaultBlockState());
        deniedBricks = base.offset(-1, 0, -3);
        level.setBlockAndUpdate(deniedBricks, Blocks.STONE_BRICKS.defaultBlockState());
        cactus = base.offset(-3, 0, -3);
        level.setBlockAndUpdate(cactus.below(), Blocks.SAND.defaultBlockState());
        level.setBlockAndUpdate(cactus, Blocks.CACTUS.defaultBlockState());
        fire = base.offset(-3, 0, 3);
        level.setBlockAndUpdate(fire.below(), Blocks.NETHERRACK.defaultBlockState());
        level.setBlockAndUpdate(fire, Blocks.FIRE.defaultBlockState());
        litCampfire = base.offset(3, 0, -3);
        level.setBlockAndUpdate(litCampfire, Blocks.CAMPFIRE.defaultBlockState());
        unlitCampfire = base.offset(3, 0, 3);
        level.setBlockAndUpdate(unlitCampfire, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false));
        magma = base.offset(0, 0, -4);
        level.setBlockAndUpdate(magma, Blocks.MAGMA_BLOCK.defaultBlockState());
        berryBush = base.offset(-3, 0, 0);
        level.setBlockAndUpdate(berryBush, Blocks.SWEET_BERRY_BUSH.defaultBlockState());

        // A squid with a baby turtle, and a squid under a player's boat, each in their own glass tank.
        BlockPos turtleTank = buildTank(base.offset(16, 0, -4));
        spawn(EntityTypes.SQUID, turtleTank.offset(2, 1, 2));
        turtle = spawn(EntityTypes.TURTLE, turtleTank.offset(6, 1, 6));
        turtle.setAge(-24000);

        // Bites hard enough to break a boat at once, which only boats without a chest should do.
        Balm.config().updateLocalConfig(MoreInteractionsConfig.class, settings -> settings.squids.damage = 10.0f);
        boat = sailingOver(buildTank(base.offset(48, 0, -4)), EntityTypes.OAK_BOAT, "SmokeSailor");
        chestBoat = sailingOver(buildTank(base.offset(80, 0, -4)), EntityTypes.OAK_CHEST_BOAT, "SmokeTrader");

        BlockPos scaredTank = buildTank(base.offset(112, 0, -4));
        scaredSquid = spawn(EntityTypes.SQUID, scaredTank.offset(4, 0, 4));
        scaredBoat = spawn(EntityTypes.OAK_BOAT, scaredTank.offset(4, 5, 4));
        scaredSailor = spawnPlayer("SmokePoker", scaredBoat.position());
        sailors.put(scaredSailor, scaredBoat);

        // A boat on an ice road, and a squid under the ice that already chased it before it got there.
        BlockPos iceTank = buildTank(base.offset(144, 0, -4));
        for (int x = 0; x < 9; x++) {
            for (int z = 0; z < 9; z++) {
                level.setBlockAndUpdate(iceTank.offset(x, 4, z), Blocks.PACKED_ICE.defaultBlockState());
            }
        }
        iceBoat = spawn(EntityTypes.OAK_BOAT, iceTank.offset(4, 5, 4));
        skater = spawnPlayer("SmokeSkater", iceBoat.position());
        sailors.put(skater, iceBoat);
        iceSquid = spawn(EntityTypes.SQUID, iceTank.offset(4, 2, 4));

        // A baby turtle in a glass box of water at the bottom of a squid's tank, close enough to the lid to be in reach.
        // The squid is already after it, as if it saw the turtle before the glass was there.
        BlockPos glassTank = buildTank(base.offset(176, 0, -4));
        BlockPos box = glassTank.offset(4, 0, 4);
        for (Direction side : Direction.values()) {
            if (side != Direction.DOWN) {
                level.setBlockAndUpdate(box.relative(side), Blocks.GLASS.defaultBlockState());
            }
        }
        glassTurtle = spawnStill(EntityTypes.TURTLE, box);
        glassTurtle.setPos(glassTurtle.getX(), glassTurtle.getY() + 0.7, glassTurtle.getZ());
        glassTurtle.setAge(-24000);
        glassSquid = spawn(EntityTypes.SQUID, glassTank.offset(4, 3, 4));
        glassSquid.setTarget(glassTurtle);

        // A baby turtle held just above a squid's tank: out of the water, but in plain sight.
        BlockPos shoreTank = buildTank(base.offset(208, 0, -4));
        shoreSquid = spawn(EntityTypes.SQUID, shoreTank.offset(4, 1, 4));
        beachTurtle = spawnStill(EntityTypes.TURTLE, shoreTank.offset(4, 6, 4));
        beachTurtle.setAge(-24000);
    }

    /** A squid in a tank, and a player sailing over it in a boat of {@code type}. */
    private AbstractBoat sailingOver(BlockPos tank, EntityType<? extends AbstractBoat> type, String sailorName) {
        spawn(EntityTypes.SQUID, tank.offset(4, 0, 4));
        AbstractBoat sailed = spawn(type, tank.offset(4, 5, 4));
        ServerPlayer sailor = spawnPlayer(sailorName, sailed.position());
        sailors.put(sailor, sailed);
        return sailed;
    }

    private void boardBoats() {
        sailors.forEach((sailor, boarded) -> check(sailor.getName().getString() + " boards the boat", sailor.startRiding(boarded)));
        check("the boats of the sailors float", boat.isInWater() && chestBoat.isInWater() && scaredBoat.isInWater());
        check("the boat on the ice stands on it", !iceBoat.isInWater());
        iceSquid.setTarget(skater);
    }

    private void testSwordShearing() {
        hold(new ItemStack(Items.IRON_SWORD));
        float health = sheep.getHealth();
        forgetPackets();
        interact(sheep);
        check("a sword shears a sheep", sheep.isSheared());
        check("shearing with a sword sends wool particles", sentItemParticles());
        check("the sheared sheep drops wool", itemsNear(sheep, stack -> stack.is(ItemTags.WOOL)) > 0);
        check("shearing with a sword hurts the sheep", sheep.getHealth() < health);
        check("shearing uses sword durability", player.getMainHandItem().getDamageValue() == 1);
    }

    private void testFeatherPlucking() {
        hold(new ItemStack(Items.SHEARS));
        float health = chicken.getHealth();
        forgetPackets();
        interact(chicken);
        check("shears pluck a feather off a chicken", itemsNear(chicken, stack -> stack.is(Items.FEATHER)) > 0);
        check("plucking sends feather particles", sentItemParticles());
        check("plucking hurts the chicken", chicken.getHealth() < health);
        check("plucking uses shears durability", player.getMainHandItem().getDamageValue() == 1);
    }

    private void testBrickCracking() {
        hold(new ItemStack(Items.IRON_PICKAXE));
        useOn(bricks, Direction.UP);
        check("a pickaxe cracks stone bricks", level.getBlockState(bricks).is(Blocks.CRACKED_STONE_BRICKS));
        check("cracking uses pickaxe durability", player.getMainHandItem().getDamageValue() == 1);
    }

    /** What's in the off hand goes first when it has a use of its own; sneaking uses the tool anyway. */
    private void testOtherHand() {
        hold(new ItemStack(Items.IRON_PICKAXE));
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.TORCH, 4));
        useOn(lowBricks, Direction.UP, InteractionHand.MAIN_HAND);
        check("a pickaxe leaves bricks alone with a torch in the off hand", level.getBlockState(lowBricks).is(Blocks.STONE_BRICKS));
        // The client sends the off-hand click next, because the main hand did nothing.
        useOn(lowBricks, Direction.UP, InteractionHand.OFF_HAND);
        check("the torch in the off hand is placed on the bricks", level.getBlockState(lowBricks.above()).is(Blocks.TORCH));
        player.setShiftKeyDown(true);
        useOn(lowBricks, Direction.UP, InteractionHand.MAIN_HAND);
        player.setShiftKeyDown(false);
        check("sneaking cracks the bricks with a torch in the off hand", level.getBlockState(lowBricks).is(Blocks.CRACKED_STONE_BRICKS));

        for (Item item : List.of(Items.SHIELD, Items.WATER_BUCKET, Items.FLINT_AND_STEEL, Items.PAINTING,
                Items.IRON_SPEAR, Items.BOW, Items.FISHING_ROD, Items.SPYGLASS, Items.ENDER_PEARL, Items.FIREWORK_ROCKET, Items.OAK_BOAT, Items.ITEM_FRAME)) {
            player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(item));
            useOn(framedBricks, Direction.UP, InteractionHand.MAIN_HAND);
            check("a pickaxe leaves bricks alone with " + item + " in the off hand", level.getBlockState(framedBricks).is(Blocks.STONE_BRICKS));
            level.setBlockAndUpdate(framedBricks, Blocks.STONE_BRICKS.defaultBlockState());
        }
        useOn(framedBricks, Direction.UP, InteractionHand.OFF_HAND);
        check("the item frame in the off hand is hung on the bricks",
                !level.getEntitiesOfClass(ItemFrame.class, new AABB(framedBricks.above())).isEmpty());
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.SHIELD));
        player.setShiftKeyDown(true);
        useOn(framedBricks, Direction.UP, InteractionHand.MAIN_HAND);
        player.setShiftKeyDown(false);
        check("sneaking cracks the bricks with a shield in the off hand", level.getBlockState(framedBricks).is(Blocks.CRACKED_STONE_BRICKS));

        hold(new ItemStack(Items.IRON_SWORD));
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.SHEARS));
        float health = neatSheep.getHealth();
        interact(neatSheep, InteractionHand.MAIN_HAND);
        check("a sword leaves a sheep alone with shears in the off hand", !neatSheep.isSheared());
        interact(neatSheep, InteractionHand.OFF_HAND);
        check("the shears in the off hand shear the sheep without hurting it", neatSheep.isSheared() && neatSheep.getHealth() == health);

        hold(new ItemStack(Items.IRON_SWORD));
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.WHEAT, 4));
        interact(hungrySheep, InteractionHand.MAIN_HAND);
        check("a sword leaves a sheep alone with wheat in the off hand", !hungrySheep.isSheared());
        interact(hungrySheep, InteractionHand.OFF_HAND);
        check("the wheat in the off hand feeds the sheep", hungrySheep.isInLove());
        player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
    }

    /** Food goes first while the player can eat it, and drinks always do. */
    private void testFoodInOtherHand() {
        BlockPos wall = lowBricks;
        level.setBlockAndUpdate(wall, Blocks.STONE_BRICKS.defaultBlockState());
        hold(new ItemStack(Items.IRON_PICKAXE));
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.BREAD));
        player.getFoodData().setFoodLevel(10);
        useOn(wall, Direction.NORTH, InteractionHand.MAIN_HAND);
        check("a pickaxe leaves bricks alone with food in the off hand of a hungry player", level.getBlockState(wall).is(Blocks.STONE_BRICKS));
        player.getFoodData().setFoodLevel(20);
        useOn(wall, Direction.NORTH, InteractionHand.MAIN_HAND);
        check("a pickaxe cracks bricks with food in the off hand of a player who isn't hungry", level.getBlockState(wall).is(Blocks.CRACKED_STONE_BRICKS));

        level.setBlockAndUpdate(wall, Blocks.STONE_BRICKS.defaultBlockState());
        for (Item item : List.of(Items.GOLDEN_APPLE, Items.POTION, Items.MILK_BUCKET, Items.HONEY_BOTTLE)) {
            player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(item));
            useOn(wall, Direction.NORTH, InteractionHand.MAIN_HAND);
            check("a pickaxe leaves bricks alone with " + item + " in the off hand, hungry or not", level.getBlockState(wall).is(Blocks.STONE_BRICKS));
            level.setBlockAndUpdate(wall, Blocks.STONE_BRICKS.defaultBlockState());
        }
        player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
    }

    /** What vanilla does with leads goes before shearing and plucking; sneaking uses the tool anyway. */
    private void testLeads() {
        hold(new ItemStack(Items.IRON_SWORD));
        ledSheep.setLeashedTo(player, true);
        float health = ledSheep.getHealth();
        interact(ledSheep);
        check("clicking a sheep you lead with a sword lets it go", !ledSheep.isLeashed());
        check("letting a sheep go doesn't shear or hurt it", !ledSheep.isSheared() && ledSheep.getHealth() == health);
        ledSheep.setLeashedTo(player, true);
        player.setShiftKeyDown(true);
        interact(ledSheep);
        player.setShiftKeyDown(false);
        check("sneaking shears a sheep you lead", ledSheep.isSheared() && ledSheep.isLeashed());

        // A chicken tied to something else: in vanilla, shears cut its lead.
        hold(new ItemStack(Items.SHEARS));
        ledChicken.setLeashedTo(pig, true);
        float chickenHealth = ledChicken.getHealth();
        interact(ledChicken);
        check("shears cut a chicken's lead before they pluck it", !ledChicken.isLeashed() && ledChicken.getHealth() == chickenHealth);
        interact(ledChicken);
        check("shears pluck the chicken once its lead is off", ledChicken.getHealth() < chickenHealth);
    }

    private void testPluckingAgain() {
        hold(new ItemStack(Items.SHEARS));
        float health = chicken.getHealth();
        interact(chicken);
        check("a plucked chicken can't be plucked again right away", chicken.getHealth() == health && player.getMainHandItem().getDamageValue() == 0);
    }

    private void testBrokenToolDrops() {
        // Broken by one of this mod's interactions.
        hold(worn(Items.IRON_SWORD));
        interact(secondSheep);
        check("a worn sword breaks shearing a sheep", player.getMainHandItem().isEmpty());
        check("the broken iron sword drops an iron ingot", itemsNear(player, stack -> stack.is(Items.IRON_INGOT)) == 1);

        // Broken the vanilla way, by hitting something.
        hold(worn(Items.WOODEN_SWORD));
        player.attack(pig);
        check("a worn wooden sword breaks on a hit", player.getMainHandItem().isEmpty());
        check("the broken wooden sword drops planks", itemsNear(player, stack -> stack.is(ItemTags.PLANKS)) == 1);

        // The broken tool's own data counts: this stone sword is repaired with diamonds.
        ItemStack diamondRepaired = worn(Items.STONE_SWORD);
        diamondRepaired.set(DataComponents.REPAIRABLE, new Repairable(HolderSet.direct(Items.DIAMOND.builtInRegistryHolder())));
        hold(diamondRepaired);
        player.getMainHandItem().hurtAndBreak(1, player, InteractionHand.MAIN_HAND);
        check("a broken sword repaired with diamonds drops a diamond", itemsNear(player, stack -> stack.is(Items.DIAMOND)) == 1);
    }

    /** brokenToolDrops: netherite drops scrap, the overrides and the drop chance work, and armor drops only when it's turned on. */
    private void testBrokenToolSettings() {
        MoreInteractionsConfig.BrokenToolDrops before = MoreInteractions.config().brokenToolDrops;
        List<String> overridesBefore = new ArrayList<>(before.overrides);
        int chanceBefore = before.chance;
        boolean armorBefore = before.armor;

        check("a broken netherite sword drops netherite scrap, not an ingot", dropsFromBreaking(Items.NETHERITE_SWORD, Items.NETHERITE_SCRAP) == 1
                && countNear(player, stack -> stack.is(Items.NETHERITE_INGOT)) == 0);
        check("broken shears drop an iron ingot", dropsFromBreaking(Items.SHEARS, Items.IRON_INGOT) == 1);

        Balm.config().updateLocalConfig(MoreInteractionsConfig.class, config -> config.brokenToolDrops.overrides = new ArrayList<>(List.of(
                "minecraft:golden_sword -> minecraft:stick",
                "minecraft:gold_ingot -> minecraft:gold_nugget",
                "minecraft:iron_sword -> minecraft:air",
                "minecraft:shears -> minecraft:iron_nugget",
                "minecraft:fishing_rod -> minecraft:string",
                "minecraft:bow -> minecraft:bone",
                "minecraft:flint_and_steel -> minecraft:flint",
                "minecraft:shield -> minecraft:leather",
                "minecraft:leather_helmet -> minecraft:rabbit_hide",
                "Not an item!",
                "minecraft:copper_ingot -> minecraft:no_such_item")));
        BrokenToolDrops.loadOverrides();
        check("a tool's own override wins over its material's", dropsFromBreaking(Items.GOLDEN_SWORD, Items.STICK) == 1
                && countNear(player, stack -> stack.is(Items.GOLD_NUGGET)) == 0);
        check("a material's override replaces the material", dropsFromBreaking(Items.GOLDEN_PICKAXE, Items.GOLD_NUGGET) == 1);
        check("an override to minecraft:air drops nothing", dropsFromBreaking(Items.IRON_SWORD, Items.IRON_INGOT) == 0);
        check("an override for shears wins over their iron ingot", dropsFromBreaking(Items.SHEARS, Items.IRON_NUGGET) == 1);
        check("an override works for a fishing rod, which has no material of its own", dropsFromBreaking(Items.FISHING_ROD, Items.STRING) == 1);
        check("an override works for a bow", dropsFromBreaking(Items.BOW, Items.BONE) == 1);
        check("an override works for a flint and steel", dropsFromBreaking(Items.FLINT_AND_STEEL, Items.FLINT) == 1);
        check("an override works for a shield", dropsFromBreaking(EquipmentSlot.OFFHAND, Items.SHIELD, Items.LEATHER) == 1);
        check("an override for armor waits for brokenToolDrops.armor", dropsFromBreaking(EquipmentSlot.HEAD, Items.LEATHER_HELMET, Items.RABBIT_HIDE) == 0
                && player.getItemBySlot(EquipmentSlot.HEAD).isEmpty());

        Balm.config().updateLocalConfig(MoreInteractionsConfig.class, config -> {
            config.brokenToolDrops.overrides = overridesBefore;
            config.brokenToolDrops.chance = 0;
        });
        BrokenToolDrops.loadOverrides();
        check("with chance = 0 a broken tool drops nothing", dropsFromBreaking(Items.IRON_AXE, Items.IRON_INGOT) == 0);

        Balm.config().updateLocalConfig(MoreInteractionsConfig.class, config -> {
            config.brokenToolDrops.chance = 100;
            config.brokenToolDrops.armor = false;
        });
        check("broken armor drops nothing while brokenToolDrops.armor is off", dropsFromBreaking(EquipmentSlot.HEAD, Items.GOLDEN_HELMET, Items.GOLD_INGOT) == 0
                && player.getItemBySlot(EquipmentSlot.HEAD).isEmpty());
        Balm.config().updateLocalConfig(MoreInteractionsConfig.class, config -> config.brokenToolDrops.armor = true);
        check("broken armor drops its material with brokenToolDrops.armor on", dropsFromBreaking(EquipmentSlot.FEET, Items.IRON_BOOTS, Items.IRON_INGOT) == 1);
        // The overrides are the default ones again, and the drop chance is 100%.
        check("a broken shield without an override drops nothing", dropsFromBreaking(EquipmentSlot.OFFHAND, Items.SHIELD, Items.OAK_PLANKS) == 0
                && player.getOffhandItem().isEmpty());

        Balm.config().updateLocalConfig(MoreInteractionsConfig.class, config -> {
            config.brokenToolDrops.chance = chanceBefore;
            config.brokenToolDrops.armor = armorBefore;
        });
    }

    /** Breaks a worn {@code tool} in the main hand, and counts the {@code drop} items it left behind. */
    private int dropsFromBreaking(Item tool, Item drop) {
        return dropsFromBreaking(EquipmentSlot.MAINHAND, tool, drop);
    }

    /** Breaks a worn {@code item} in {@code slot}, the way vanilla wears out tools and armor, and counts the {@code drop} items it left behind. */
    private int dropsFromBreaking(EquipmentSlot slot, Item item, Item drop) {
        int before = countNear(player, stack -> stack.is(drop));
        player.setItemSlot(slot, worn(item));
        player.getItemBySlot(slot).hurtAndBreak(1, player, slot);
        return countNear(player, stack -> stack.is(drop)) - before;
    }

    /** With the damage settings at 0 the interactions still work, without hurting anyone. */
    private void testNoDamage() {
        MoreInteractionsConfig before = MoreInteractions.config();
        float shearDamage = before.shearWithSword.damage;
        float pluckDamage = before.pluckFeathers.damage;
        float cactusDamage = before.touchCactus.damage;
        Balm.config().updateLocalConfig(MoreInteractionsConfig.class, config -> {
            config.shearWithSword.damage = 0;
            config.pluckFeathers.damage = 0;
            config.touchCactus.damage = 0;
        });

        hold(new ItemStack(Items.IRON_SWORD));
        float sheepHealth = calmSheep.getHealth();
        interact(calmSheep);
        check("with damage = 0 a sword shears a sheep", calmSheep.isSheared());
        check("with damage = 0 shearing doesn't hurt the sheep", calmSheep.getHealth() == sheepHealth);

        hold(new ItemStack(Items.SHEARS));
        float chickenHealth = calmChicken.getHealth();
        int feathers = itemsNear(calmChicken, stack -> stack.is(Items.FEATHER));
        interact(calmChicken);
        check("with damage = 0 shears pluck a feather", itemsNear(calmChicken, stack -> stack.is(Items.FEATHER)) == feathers + 1);
        check("with damage = 0 plucking doesn't hurt the chicken", calmChicken.getHealth() == chickenHealth);
        // An unhurt chicken has no hurt time to wait for: only its regrowing feather stops a second pluck.
        interact(calmChicken);
        check("with damage = 0 a plucked chicken can't be plucked again right away",
                itemsNear(calmChicken, stack -> stack.is(Items.FEATHER)) == feathers + 1 && player.getMainHandItem().getDamageValue() == 1);

        // Before testTouchCactus, so the player isn't still invulnerable from that.
        hold(ItemStack.EMPTY);
        float playerHealth = player.getHealth();
        punch(cactus, ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK);
        punch(cactus, ServerboundPlayerActionPacket.Action.ABORT_DESTROY_BLOCK);
        check("with damage = 0 punching a cactus doesn't hurt", player.getHealth() == playerHealth);

        Balm.config().updateLocalConfig(MoreInteractionsConfig.class, config -> {
            config.shearWithSword.damage = shearDamage;
            config.pluckFeathers.damage = pluckDamage;
            config.touchCactus.damage = cactusDamage;
        });
    }

    /** Mistakes in the crackBricks list are skipped, as they are when the server starts: the good entries still work. */
    private void testBadBricksEntry() {
        List<String> bricksBefore = new ArrayList<>(MoreInteractions.config().crackBricks.bricks);
        Balm.config().updateLocalConfig(MoreInteractionsConfig.class, config -> config.crackBricks.bricks = new ArrayList<>(List.of(
                "minecraft:mossy_stone_bricks",
                "minecraft:mossy_stone_bricks -> minecraft:no_such_block",
                "minecraft:no_such_bricks -> minecraft:cracked_stone_bricks",
                "Not a block! -> minecraft:cracked_stone_bricks",
                "",
                "minecraft:deepslate_bricks -> minecraft:cracked_deepslate_bricks")));
        BrickCracking.loadBricks();

        hold(new ItemStack(Items.IRON_PICKAXE));
        useOn(badBricks, Direction.UP);
        check("a bad crackBricks entry is skipped", level.getBlockState(badBricks).is(Blocks.MOSSY_STONE_BRICKS));
        useOn(goodBricks, Direction.UP);
        check("the good crackBricks entries still work next to bad ones", level.getBlockState(goodBricks).is(Blocks.CRACKED_DEEPSLATE_BRICKS));

        Balm.config().updateLocalConfig(MoreInteractionsConfig.class, config -> config.crackBricks.bricks = bricksBefore);
        BrickCracking.loadBricks();
    }

    /** Bricks and items from another mod (see {@link OtherMod}) take part without being listed or tagged. */
    private void testOtherMods() {
        hold(new ItemStack(Items.IRON_PICKAXE));
        check("bricks from another mod crack", crack("ruby_bricks") == OtherMod.block("cracked_ruby_bricks"));
        check("tiles from another mod crack", crack("topaz_tiles") == OtherMod.block("topaz_tiles_cracked"));
        int wear = player.getMainHandItem().getDamageValue();
        check("bricks without a cracked version stay whole", crack("plain_bricks") == OtherMod.block("plain_bricks"));
        check("a block from another mod that isn't bricks or tiles stays whole", crack("ruby_lamp") == OtherMod.block("ruby_lamp"));
        check("unbreakable bricks from another mod stay whole", crack("vault_bricks") == OtherMod.block("vault_bricks"));

        List<String> bricksBefore = new ArrayList<>(MoreInteractions.config().crackBricks.bricks);
        Balm.config().updateLocalConfig(MoreInteractionsConfig.class, config -> config.crackBricks.bricks = new ArrayList<>(List.of(
                "smoketest:ruby_bricks -> smoketest:ruby_bricks",
                "smoketest:topaz_tiles -> minecraft:cobblestone")));
        check("a crackBricks entry that turns a block into itself keeps it whole", crack("ruby_bricks") == OtherMod.block("ruby_bricks"));
        check("bricks that stay whole cost no durability", player.getMainHandItem().getDamageValue() == wear);
        check("a crackBricks entry goes before the cracked version another mod has", crack("topaz_tiles") == Blocks.COBBLESTONE);
        Balm.config().updateLocalConfig(MoreInteractionsConfig.class, config -> {
            config.crackBricks.bricks = bricksBefore;
            config.crackBricks.moddedBricks = false;
        });
        check("with moddedBricks off bricks from another mod stay whole", crack("ruby_bricks") == OtherMod.block("ruby_bricks"));
        Balm.config().updateLocalConfig(MoreInteractionsConfig.class, config -> config.crackBricks.moddedBricks = true);
        BrickCracking.loadBricks();

        for (Item item : List.of(OtherMod.item("ruby_bow"), OtherMod.item("ruby_fishing_rod"))) {
            player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(item));
            check("a pickaxe leaves bricks alone with " + item + " from another mod in the off hand", crack("ruby_bricks") == OtherMod.block("ruby_bricks"));
        }
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(OtherMod.item("ruby")));
        check("a pickaxe cracks bricks with an item that has no use in the off hand", crack("ruby_bricks") == OtherMod.block("cracked_ruby_bricks"));
        player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
    }

    /** Places a block of the other mod, clicks it with what the player holds, and returns what's there then. */
    private Block crack(String path) {
        level.setBlockAndUpdate(lowBricks, OtherMod.block(path).defaultBlockState());
        useOn(lowBricks, Direction.NORTH, InteractionHand.MAIN_HAND);
        return level.getBlockState(lowBricks).getBlock();
    }

    /** With the mobGriefing game rule off, a squid's bites (set to break a boat at once) only rock a boat. */
    private void testMobGriefing() {
        AbstractBoat target = spawn(EntityTypes.OAK_BOAT, base.offset(0, 0, 6));
        level.getGameRules().set(GameRules.MOB_GRIEFING, false, server);
        bite(target);
        bite(target);
        check("with mobGriefing off a squid's bites rock a boat", target.getDamage() > 0);
        check("with mobGriefing off a squid's bites don't break a boat", !target.isRemoved());
        level.getGameRules().set(GameRules.MOB_GRIEFING, true, server);
        bite(target);
        check("with mobGriefing on a squid's bites break a boat", target.isRemoved());
        target.discard();
    }

    /** On Peaceful squids hunt nothing, baby turtles included. */
    private void testPeaceful() {
        Difficulty before = level.getDifficulty();
        check("squids hunt baby turtles in the water", SquidHunting.isPrey(glassTurtle));
        server.setDifficulty(Difficulty.PEACEFUL, true);
        check("squids leave baby turtles alone on Peaceful", !SquidHunting.isPrey(glassTurtle));
        server.setDifficulty(before, true);
    }

    /** A mod that protects land, asked after this one because it was loaded later, still gets to refuse a click first. */
    private void testClaims() {
        ClaimMod.protect(claimedBricks, deniedBricks, hungrySheep);
        hold(new ItemStack(Items.IRON_PICKAXE));
        useOn(claimedBricks, Direction.UP);
        check("a pickaxe can't crack bricks another mod protects", level.getBlockState(claimedBricks).is(Blocks.STONE_BRICKS));
        useOn(deniedBricks, Direction.UP);
        check("a pickaxe can't crack bricks where another mod denies using items", level.getBlockState(deniedBricks).is(Blocks.STONE_BRICKS));
        check("a refused click costs no durability", player.getMainHandItem().getDamageValue() == 0);
        hold(new ItemStack(Items.IRON_SWORD));
        interact(hungrySheep);
        check("a sword can't shear a sheep another mod protects", !hungrySheep.isSheared());
    }

    private void bite(AbstractBoat target) {
        target.hurtServer(level, level.damageSources().mobAttack(scaredSquid), SquidHunting.biteDamage(target));
    }

    private void testTouchCactus() {
        hold(ItemStack.EMPTY);
        float health = player.getHealth();
        punch(cactus, ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK);
        punch(cactus, ServerboundPlayerActionPacket.Action.ABORT_DESTROY_BLOCK);
        check("punching a cactus hurts", player.getHealth() < health);
    }

    private void testTouchFire() {
        punch(fire, ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK);
        check("punching fire sets you on fire", player.getRemainingFireTicks() > 0);
        player.clearFire();
        check("punching a lit campfire sets you on fire", punchSetsOnFire(litCampfire));
        check("punching an unlit campfire doesn't", !punchSetsOnFire(unlitCampfire));
        check("punching magma sets you on fire", punchSetsOnFire(magma));
    }

    private boolean punchSetsOnFire(BlockPos pos) {
        punch(pos, ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK);
        punch(pos, ServerboundPlayerActionPacket.Action.ABORT_DESTROY_BLOCK);
        boolean burning = player.getRemainingFireTicks() > 0;
        player.clearFire();
        return burning;
    }

    private void testTouchBerryBush() {
        hold(ItemStack.EMPTY);
        float health = player.getHealth();
        // Just planted, a bush has no thorns yet. Planted again here, because the one from the start may have grown by now.
        level.setBlockAndUpdate(berryBush, Blocks.SWEET_BERRY_BUSH.defaultBlockState());
        punch(berryBush, ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK);
        check("punching a freshly planted sweet berry bush doesn't hurt", player.getHealth() == health);
        // A bush breaks at the first punch, so a grown one takes its place.
        level.setBlockAndUpdate(berryBush, Blocks.SWEET_BERRY_BUSH.defaultBlockState().setValue(SweetBerryBushBlock.AGE, 1));
        punch(berryBush, ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK);
        check("punching a sweet berry bush hurts", player.getHealth() < health);
    }

    /** Everything that grows into a spike hurts to punch. */
    private void testTouchSpikes() {
        for (Block spike : List.of(Blocks.POINTED_DRIPSTONE, Blocks.SULFUR_SPIKE, Blocks.ICICLE)) {
            check("punching " + spike + " hurts", punchHurts(spike.defaultBlockState()));
        }
    }

    /** Hot and prickly blocks from another mod (see {@link OtherMod}) hurt like the vanilla ones, without being tagged. */
    private void testTouchOtherMods() {
        check("punching a cactus from another mod hurts", punchHurts(OtherMod.block("ruby_cactus").defaultBlockState()));
        BlockState bush = OtherMod.block("ruby_berry_bush").defaultBlockState();
        check("punching a freshly planted berry bush from another mod doesn't hurt", !punchHurts(bush));
        check("punching a berry bush from another mod hurts", punchHurts(bush.setValue(SweetBerryBushBlock.AGE, 1)));
        check("punching a lamp from another mod doesn't hurt", !punchHurts(OtherMod.block("ruby_lamp").defaultBlockState()));

        level.setBlockAndUpdate(lowBricks, OtherMod.block("ruby_magma").defaultBlockState());
        check("punching magma from another mod sets you on fire", punchSetsOnFire(lowBricks));
        level.setBlockAndUpdate(lowBricks.below(), Blocks.SOUL_SAND.defaultBlockState());
        level.setBlockAndUpdate(lowBricks, OtherMod.block("ruby_fire").defaultBlockState());
        check("punching fire from another mod sets you on fire", punchSetsOnFire(lowBricks));
        level.setBlockAndUpdate(lowBricks, Blocks.AIR.defaultBlockState());
    }

    /** Places {@code state} and punches it, as a healthy player who wasn't hurt just before. */
    private boolean punchHurts(BlockState state) {
        level.setBlockAndUpdate(lowBricks, state);
        hold(ItemStack.EMPTY);
        player.setHealth(player.getMaxHealth());
        player.damageCooldownTime = 0;
        punch(lowBricks, ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK);
        punch(lowBricks, ServerboundPlayerActionPacket.Action.ABORT_DESTROY_BLOCK);
        return player.getHealth() < player.getMaxHealth();
    }

    private void startEating() {
        Balm.config().updateLocalConfig(MoreInteractionsConfig.class, config -> config.foodPoisoning.chance = 100);
        player.getFoodData().setFoodLevel(10);
        hold(new ItemStack(Items.BEEF, 4));
        forgetPackets();
        player.connection.handleUseItem(new ServerboundUseItemPacket(InteractionHand.MAIN_HAND, ++sequence, player.getYRot(), player.getXRot()));
        check("the player starts eating raw beef", player.isUsingItem());
    }

    private void checkFoodPoisoning() {
        check("the raw beef was eaten", player.getMainHandItem().getCount() == 3);
        check("raw beef gives food poisoning (Hunger)", player.hasEffect(MobEffects.HUNGER));
        check("food poisoning shows a message above the hotbar", sent(ClientboundSystemChatPacket.class, packet -> packet.overlay()
                && packet.content().getContents() instanceof TranslatableContents message && message.getKey().equals(FoodPoisoning.MESSAGE)));
        check("food poisoning plays a sound", sent(ClientboundSoundPacket.class, packet -> packet.getSound().value() == SoundEvents.FOX_SPIT));
    }

    private void checkSquids() {
        check("a squid hunts the baby turtle", !turtle.isAlive() || turtle.getHealth() < turtle.getMaxHealth());
        check("a squid attacks the boat of a sailing player", boat.isRemoved() || boatDamage > 0);
        check("a squid bites a chest boat", chestBoatDamage > 0);
        check("a squid's bites don't break a chest boat", !chestBoat.isRemoved());
        check("a squid that was hurt flees instead of biting", scaredBoatDamage == 0 && !scaredBoat.isRemoved());
        check("a squid under the ice doesn't bite a boat on top of it", iceBoatDamage == 0 && !iceBoat.isRemoved());
        check("a squid swims up to a baby turtle behind glass", glassTurtleHunted);
        check("a squid can't bite a baby turtle through glass", glassTurtle.isAlive() && glassTurtle.getHealth() == glassTurtle.getMaxHealth());
        check("a squid leaves a baby turtle out of the water alone", beachTurtle.isAlive() && !beachTurtleHunted);
    }

    private void finish() {
        done = true;
        LOG.info("[smoketest] DONE: {} passed, {} failed", passed, failed);
        server.halt(false);
    }

    private void check(String what, boolean ok) {
        if (ok) {
            passed++;
            LOG.info("[smoketest] PASS {}", what);
        } else {
            failed++;
            LOG.error("[smoketest] FAIL {}", what);
        }
    }

    private ServerPlayer spawnPlayer(String name, Vec3 at) {
        GameProfile profile = new GameProfile(UUID.randomUUID(), name);
        CommonListenerCookie cookie = CommonListenerCookie.createInitial(profile, false);
        ServerPlayer mock = new ServerPlayer(server, level, profile, cookie.clientInformation());
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        lastChannel = new EmbeddedChannel(connection);
        server.getPlayerList().placeNewPlayer(connection, mock, cookie);
        mock.connection.handleAcceptPlayerLoad(new ServerboundPlayerLoadedPacket());
        confirmTeleport(mock);
        mock.snapTo(at.x, at.y, at.z);
        return mock;
    }

    /** Answers the teleport sent on login, as a client does: until then the server ignores clicks on blocks. */
    private static void confirmTeleport(ServerPlayer mock) {
        try {
            Field awaiting = ServerGamePacketListenerImpl.class.getDeclaredField("awaitingTeleport");
            awaiting.setAccessible(true);
            mock.connection.handleAcceptTeleportPacket(new ServerboundAcceptTeleportationPacket(awaiting.getInt(mock.connection),
                    mock.getX(), mock.getY(), mock.getZ(), mock.getYRot(), mock.getXRot()));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Can't confirm the login teleport", e);
        }
    }

    private <T extends Entity> T spawn(EntityType<T> type, BlockPos at) {
        T entity = type.create(level, EntitySpawnReason.COMMAND);
        entity.snapTo(Vec3.atBottomCenterOf(at));
        level.addFreshEntity(entity);
        return entity;
    }

    private <T extends Mob> T spawnStill(EntityType<T> type, BlockPos at) {
        T mob = spawn(type, at);
        mob.setNoAi(true);
        return mob;
    }

    /** A 9x9 tank of water, 5 deep, with glass walls. Returns the inside corner at the bottom. */
    private BlockPos buildTank(BlockPos corner) {
        for (int x = -1; x <= 9; x++) {
            for (int z = -1; z <= 9; z++) {
                boolean wall = x == -1 || x == 9 || z == -1 || z == 9;
                for (int y = 0; y <= 5; y++) {
                    BlockPos pos = corner.offset(x, y, z);
                    if (wall) {
                        level.setBlockAndUpdate(pos, Blocks.GLASS.defaultBlockState());
                    } else if (y < 5) {
                        level.setBlockAndUpdate(pos, Blocks.WATER.defaultBlockState());
                    }
                }
            }
        }
        return corner;
    }

    private static ItemStack worn(Item tool) {
        ItemStack stack = new ItemStack(tool);
        stack.setDamageValue(stack.getMaxDamage() - 1);
        return stack;
    }

    private void hold(ItemStack stack) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
    }

    private void interact(Entity target) {
        interact(target, InteractionHand.MAIN_HAND);
    }

    private void interact(Entity target, InteractionHand hand) {
        Vec3 location = new Vec3(0, target.getBbHeight() / 2, 0);
        player.connection.handleInteract(new ServerboundInteractPacket(target.getId(), hand, location, player.isShiftKeyDown()));
    }

    private void useOn(BlockPos pos, Direction face) {
        useOn(pos, face, InteractionHand.MAIN_HAND);
    }

    private void useOn(BlockPos pos, Direction face, InteractionHand hand) {
        Vec3 hit = Vec3.atCenterOf(pos).add(face.getStepX() * 0.5, face.getStepY() * 0.5, face.getStepZ() * 0.5);
        player.connection.handleUseItemOn(new ServerboundUseItemOnPacket(hand, new BlockHitResult(hit, face, pos, false), ++sequence));
    }

    private void punch(BlockPos pos, ServerboundPlayerActionPacket.Action action) {
        player.connection.handlePlayerAction(new ServerboundPlayerActionPacket(action, pos, Direction.UP, ++sequence));
    }

    private void forgetPackets() {
        channel.outboundMessages().clear();
    }

    /** Whether the server sent the player a {@code type} packet that passes {@code filter}, since {@link #forgetPackets}. */
    private <P> boolean sent(Class<P> type, Predicate<P> filter) {
        return channel.outboundMessages().stream().anyMatch(message -> type.isInstance(message) && filter.test(type.cast(message)));
    }

    private boolean sentItemParticles() {
        return sent(ClientboundLevelParticlesPacket.class, packet -> packet.particle().getType() == ParticleTypes.ITEM);
    }

    /** How many items pass {@code filter} on the ground around {@code center}, counting every stack's size. */
    private int countNear(Entity center, Predicate<ItemStack> filter) {
        return level.getEntitiesOfClass(ItemEntity.class, center.getBoundingBox().inflate(1.5), item -> filter.test(item.getItem()))
                .stream().mapToInt(item -> item.getItem().getCount()).sum();
    }

    private int itemsNear(Entity center, Predicate<ItemStack> filter) {
        return level.getEntitiesOfClass(ItemEntity.class, center.getBoundingBox().inflate(1.5), item -> filter.test(item.getItem())).size();
    }
}
