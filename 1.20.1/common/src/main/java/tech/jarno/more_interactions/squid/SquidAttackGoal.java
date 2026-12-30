package tech.jarno.more_interactions.squid;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/** Swims a squid to its target and bites it (or the boat the target sits in). */
public class SquidAttackGoal extends Goal {

    private static final int ATTACK_COOLDOWN = 20;

    private final Squid squid;
    private int cooldown;

    public SquidAttackGoal(Squid squid) {
        this.squid = squid;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        LivingEntity target = squid.getTarget();
        // A squid that was hurt flees first: its vanilla flee goal steers it while this goal waits.
        return target != null && target.isAlive() && squid.isInWaterOrBubble() && SquidHunting.isPrey(target) && !SquidHunting.isFleeing(squid);
    }

    @Override
    public boolean canContinueToUse() {
        return canUse();
    }

    @Override
    public void start() {
        cooldown = 0;
    }

    @Override
    public void stop() {
        squid.setMovementVector(0, 0, 0);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity target = squid.getTarget();
        if (target == null) {
            return;
        }
        Entity bitten = SquidHunting.attackedEntity(target);

        Vec3 toTarget = bitten.position().add(0, bitten.getBbHeight() / 2, 0).subtract(squid.position());
        double distance = toTarget.length();
        if (distance > 1.0E-4) {
            // Faster from far away, slower up close so the squid doesn't overshoot.
            Vec3 movement = toTarget.normalize().scale(Mth.clamp(distance / 20.0, 0.1, 0.3));
            squid.setMovementVector((float) movement.x, (float) movement.y, (float) movement.z);
        }

        cooldown = Math.max(cooldown - 1, 0);
        double reach = squid.getBbWidth() * 2.0f * squid.getBbWidth() * 2.0f + bitten.getBbWidth();
        // Not through ice, glass or a wall: a squid that lost sight of its target can still end up right behind one.
        if (cooldown == 0 && squid.distanceToSqr(bitten) <= reach && squid.hasLineOfSight(bitten)) {
            cooldown = ATTACK_COOLDOWN;
            if (SquidHunting.bites() && bitten.hurt(squid.damageSources().mobAttack(squid), SquidHunting.biteDamage(bitten))) {
                squid.setLastHurtMob(target);
            }
        }
    }
}
