package tech.jarno.more_interactions.squid;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.squid.Squid;

/** Picks a target for a squid: a baby turtle in the water, or a player in a boat that floats. */
public class SquidTargetGoal<T extends LivingEntity> extends NearestAttackableTargetGoal<T> {

    public SquidTargetGoal(Squid squid, Class<T> targetType) {
        super(squid, targetType, 10, false, false, (target, level) -> SquidHunting.isPrey(target));
    }

    @Override
    public boolean canUse() {
        return mob.isInWater() && super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        LivingEntity target = mob.getTarget();
        // Stop once the turtle has grown up or left the water, the player has left their boat or landed it, or the setting was turned off.
        return target != null && SquidHunting.isPrey(target) && super.canContinueToUse();
    }
}
