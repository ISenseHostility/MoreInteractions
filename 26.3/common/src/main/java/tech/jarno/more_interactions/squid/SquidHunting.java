package tech.jarno.more_interactions.squid;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.animal.squid.Squid;
import net.minecraft.world.entity.animal.turtle.Turtle;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;
import tech.jarno.more_interactions.MoreInteractions;
import tech.jarno.more_interactions.MoreInteractionsConfig;

/** Squids (glow squids too) hunt baby turtles and attack the boats of players sailing over them. */
public final class SquidHunting {

    /** How close an attacker has to be for the vanilla flee goal to run from it (Squid.SquidFleeGoal). */
    private static final double FLEE_DISTANCE = 10.0;
    /** A boat breaks once its damage goes past 40; each point of damage it takes adds 10 (VehicleEntity#hurtServer). */
    private static final float BOAT_BREAKS_ABOVE = 40.0f;
    private static final float BOAT_DAMAGE_SCALE = 10.0f;

    private SquidHunting() {
    }

    /**
     * Gives a squid its hunting goals, right after it registered its vanilla ones.
     * The vanilla goals stay: the squid still swims around and flees when it's hurt.
     */
    public static void addGoals(Squid squid, GoalSelector goals, GoalSelector targets) {
        goals.addGoal(0, new SquidAttackGoal(squid));
        targets.addGoal(0, new SquidTargetGoal<>(squid, Turtle.class));
        targets.addGoal(1, new SquidTargetGoal<>(squid, Player.class));
    }

    /** Whether a squid may hunt {@code target} right now. Only in the water: a turtle on the beach or a boat on land or ice is left alone. Never on Peaceful. */
    public static boolean isPrey(LivingEntity target) {
        if (target.level().getDifficulty() == Difficulty.PEACEFUL) {
            return false;
        }
        MoreInteractionsConfig.Squids config = MoreInteractions.config().squids;
        if (target instanceof Turtle turtle) {
            return config.attackBabyTurtles && turtle.isBaby() && turtle.isInWater();
        }
        if (target instanceof Player player) {
            return config.attackBoats
                    && player.getVehicle() instanceof AbstractBoat boat
                    && boat.isInWater()
                    && !player.isCreative()
                    && !player.isSpectator();
        }
        return false;
    }

    /** What a squid actually bites when it hunts {@code target}: a player's boat (or raft), or the target itself. */
    public static Entity attackedEntity(LivingEntity target) {
        if (target instanceof Player && target.getVehicle() instanceof AbstractBoat boat) {
            return boat;
        }
        return target;
    }

    /**
     * Whether the squid is running from whatever hurt it, like its vanilla flee goal does: hunting waits until
     * the squid has calmed down (5 seconds after it was last hurt).
     */
    public static boolean isFleeing(Squid squid) {
        LivingEntity attacker = squid.getLastHurtByMob();
        return attacker != null && squid.distanceToSqr(attacker) < FLEE_DISTANCE * FLEE_DISTANCE;
    }

    /** Whether squids bite at all: a squids.damage of 0 turns the bites off. */
    public static boolean bites() {
        return MoreInteractions.config().squids.damage > 0;
    }

    /**
     * How much damage one bite does to {@code bitten}. A boat the settings protect takes no more than it can
     * without breaking, down to nothing: the bite still rocks it.
     */
    public static float biteDamage(Entity bitten) {
        MoreInteractionsConfig.Squids config = MoreInteractions.config().squids;
        float damage = Math.max(0.0f, config.damage);
        if (bitten instanceof AbstractBoat boat && !mayBreak(boat, config)) {
            float room = (BOAT_BREAKS_ABOVE - boat.getDamage()) / BOAT_DAMAGE_SCALE - 0.01f;
            damage = Math.clamp(room, 0.0f, damage);
        }
        return damage;
    }

    private static boolean mayBreak(AbstractBoat boat, MoreInteractionsConfig.Squids config) {
        return config.breakBoats && (config.breakChestBoats || !(boat instanceof ContainerEntity)) && mobsMayGrief(boat.level());
    }

    /** The mobGriefing game rule: when it's off, mobs leave everything players built alone. */
    private static boolean mobsMayGrief(Level level) {
        return !(level instanceof ServerLevel serverLevel) || serverLevel.getGameRules().get(GameRules.MOB_GRIEFING);
    }
}
