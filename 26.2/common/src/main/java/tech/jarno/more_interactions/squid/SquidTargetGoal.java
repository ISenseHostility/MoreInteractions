package tech.jarno.more_interactions.squid;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.squid.Squid;

/** Picks a target for a squid: a baby turtle, or a player in a boat. */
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
        // Stop once the turtle has grown up, the player has left their boat, or the setting was turned off.
        return target != null && SquidHunting.isPrey(target) && super.canContinueToUse();
    }
}
