package tech.jarno.more_interactions.smoketest;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.blay09.mods.balm.Balm;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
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
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.animal.turtle.Turtle;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tech.jarno.more_interactions.ModTags;
import tech.jarno.more_interactions.MoreInteractionsConfig;

import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.function.Predicate;

/**
 * A self-test for development builds made with {@code -Psmoketest}; release builds don't contain it.
 * <p>
 * It runs on a dedicated server (a flat world, difficulty Easy or harder, spawn protection off). A mock player
 * tries every interaction through the server's own packet handling, so the loader hooks run just like they do
 * for a real player. Every check is logged as "[smoketest] PASS ..." or "[smoketest] FAIL ...", then the server
 * stops. The test changes the world and sets foodPoisoning.chance to 100 in the config: use a throwaway server.
 */
public final class SmokeTest {

    private static final Logger LOG = LoggerFactory.getLogger("More Interactions smoke test");

    /** The clicks wait until the mock player's spawn invulnerability (3 seconds) is over. */
    private static final int CLICKS_AT = 80;
    private static final int EAT_AT = CLICKS_AT + 10;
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
    private Sheep sheep;
    private Sheep secondSheep;
    private Mob chicken;
    private Mob pig;
    private BlockPos bricks;
    private BlockPos cactus;
    private BlockPos fire;
    private Turtle turtle;
    private AbstractBoat boat;
    private float boatDamage;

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
        }

        if (tick == CLICKS_AT) {
            testSwordShearing();
            testFeatherPlucking();
            testBrickCracking();
            testBrokenToolDrops();
        } else if (tick == CLICKS_AT + 1) {
            testTouchCactus();
        } else if (tick == CLICKS_AT + 2) {
            testTouchFire();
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
        for (int chunkX = -1; chunkX <= 4; chunkX++) {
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
        check("is_sheep has sheep", EntityTypes.SHEEP.builtInRegistryHolder().is(ModTags.IS_SHEEP));
        check("is_chicken has chickens", EntityTypes.CHICKEN.builtInRegistryHolder().is(ModTags.IS_CHICKEN));

        // The click tests: the player in the middle, the animals and blocks around them.
        player = spawnPlayer("SmokeTester", Vec3.atBottomCenterOf(base));
        sheep = spawnStill(EntityTypes.SHEEP, base.east(2));
        secondSheep = spawnStill(EntityTypes.SHEEP, base.south(2));
        chicken = spawnStill(EntityTypes.CHICKEN, base.west(2));
        pig = spawnStill(EntityTypes.PIG, base.north(2));
        bricks = base.offset(1, 0, -1);
        level.setBlockAndUpdate(bricks, Blocks.STONE_BRICKS.defaultBlockState());
        cactus = base.offset(-3, 0, -3);
        level.setBlockAndUpdate(cactus.below(), Blocks.SAND.defaultBlockState());
        level.setBlockAndUpdate(cactus, Blocks.CACTUS.defaultBlockState());
        fire = base.offset(-3, 0, 3);
        level.setBlockAndUpdate(fire.below(), Blocks.NETHERRACK.defaultBlockState());
        level.setBlockAndUpdate(fire, Blocks.FIRE.defaultBlockState());

        // A squid with a baby turtle, and a squid under a player's boat, each in their own glass tank.
        BlockPos turtleTank = buildTank(base.offset(16, 0, -4));
        spawn(EntityTypes.SQUID, turtleTank.offset(2, 1, 2));
        turtle = spawn(EntityTypes.TURTLE, turtleTank.offset(6, 1, 6));
        turtle.setAge(-24000);

        BlockPos boatTank = buildTank(base.offset(48, 0, -4));
        spawn(EntityTypes.SQUID, boatTank.offset(4, 0, 4));
        boat = spawn(EntityTypes.OAK_BOAT, boatTank.offset(4, 5, 4));
        ServerPlayer sailor = spawnPlayer("SmokeSailor", boat.position());
        check("the sailor boards the boat", sailor.startRiding(boat));
    }

    private void testSwordShearing() {
        hold(new ItemStack(Items.IRON_SWORD));
        float health = sheep.getHealth();
        interact(sheep);
        check("a sword shears a sheep", sheep.isSheared());
        check("the sheared sheep drops wool", itemsNear(sheep, stack -> stack.is(ItemTags.WOOL)) > 0);
        check("shearing with a sword hurts the sheep", sheep.getHealth() < health);
        check("shearing uses sword durability", player.getMainHandItem().getDamageValue() == 1);
    }

    private void testFeatherPlucking() {
        hold(new ItemStack(Items.SHEARS));
        float health = chicken.getHealth();
        interact(chicken);
        check("shears pluck a feather off a chicken", itemsNear(chicken, stack -> stack.is(Items.FEATHER)) > 0);
        check("plucking hurts the chicken", chicken.getHealth() < health);
        check("plucking uses shears durability", player.getMainHandItem().getDamageValue() == 1);
    }

    private void testBrickCracking() {
        hold(new ItemStack(Items.IRON_PICKAXE));
        useOn(bricks, Direction.UP);
        check("a pickaxe cracks stone bricks", level.getBlockState(bricks).is(Blocks.CRACKED_STONE_BRICKS));
        check("cracking uses pickaxe durability", player.getMainHandItem().getDamageValue() == 1);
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
    }

    private void startEating() {
        Balm.config().updateLocalConfig(MoreInteractionsConfig.class, config -> config.foodPoisoning.chance = 100);
        player.getFoodData().setFoodLevel(10);
        hold(new ItemStack(Items.BEEF, 4));
        player.connection.handleUseItem(new ServerboundUseItemPacket(InteractionHand.MAIN_HAND, ++sequence, player.getYRot(), player.getXRot()));
        check("the player starts eating raw beef", player.isUsingItem());
    }

    private void checkFoodPoisoning() {
        check("the raw beef was eaten", player.getMainHandItem().getCount() == 3);
        check("raw beef gives food poisoning (Hunger)", player.hasEffect(MobEffects.HUNGER));
    }

    private void checkSquids() {
        check("a squid hunts the baby turtle", !turtle.isAlive() || turtle.getHealth() < turtle.getMaxHealth());
        check("a squid attacks the boat of a sailing player", boat.isRemoved() || boatDamage > 0);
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
        new EmbeddedChannel(connection);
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
        Vec3 location = new Vec3(0, target.getBbHeight() / 2, 0);
        player.connection.handleInteract(new ServerboundInteractPacket(target.getId(), InteractionHand.MAIN_HAND, location, false));
    }

    private void useOn(BlockPos pos, Direction face) {
        Vec3 hit = Vec3.atCenterOf(pos).add(face.getStepX() * 0.5, face.getStepY() * 0.5, face.getStepZ() * 0.5);
        player.connection.handleUseItemOn(new ServerboundUseItemOnPacket(InteractionHand.MAIN_HAND, new BlockHitResult(hit, face, pos, false), ++sequence));
    }

    private void punch(BlockPos pos, ServerboundPlayerActionPacket.Action action) {
        player.connection.handlePlayerAction(new ServerboundPlayerActionPacket(action, pos, Direction.UP, ++sequence));
    }

    private int itemsNear(Entity center, Predicate<ItemStack> filter) {
        return level.getEntitiesOfClass(ItemEntity.class, center.getBoundingBox().inflate(1.5), item -> filter.test(item.getItem())).size();
    }
}
