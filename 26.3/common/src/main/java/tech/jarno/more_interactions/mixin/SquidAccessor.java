package tech.jarno.more_interactions.mixin;

import net.minecraft.world.entity.animal.squid.Squid;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Lets the attack goal steer a squid: the direction it swims in, which only the squid's own goals can set. */
@Mixin(Squid.class)
public interface SquidAccessor {

    @Accessor("movementVector")
    void more_interactions$setMovementVector(Vec3 movementVector);
}
