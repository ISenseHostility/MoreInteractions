package tech.jarno.more_interactions.squid;

import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.animal.squid.Squid;
import net.minecraft.world.entity.animal.turtle.Turtle;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import tech.jarno.more_interactions.MoreInteractions;
import tech.jarno.more_interactions.MoreInteractionsConfig;

/** Squids (glow squids too) hunt baby turtles and attack the boats of players sailing over them. */
public final class SquidHunting {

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

    /** Whether a squid may hunt {@code target} right now. */
    public static boolean isPrey(LivingEntity target) {
        MoreInteractionsConfig.Squids config = MoreInteractions.config().squids;
        if (target instanceof Turtle turtle) {
            return config.attackBabyTurtles && turtle.isBaby();
        }
        if (target instanceof Player player) {
            return config.attackBoats
                    && player.getVehicle() instanceof AbstractBoat
                    && !player.isCreative()
                    && !player.isSpectator()
                    && player.level().getDifficulty() != Difficulty.PEACEFUL;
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
}
