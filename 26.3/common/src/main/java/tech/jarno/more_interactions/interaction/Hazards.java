package tech.jarno.more_interactions.interaction;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import tech.jarno.more_interactions.ModTags;
import tech.jarno.more_interactions.MoreInteractions;
import tech.jarno.more_interactions.MoreInteractionsConfig;

/**
 * Punching something hot (the more_interactions:burns_when_punched block tag) or prickly
 * (more_interactions:hurts_when_punched) with your bare hand hurts.
 */
public final class Hazards {

    private Hazards() {
    }

    /** Called when a player starts to break (punches) the block at {@code pos}. */
    public static void onPunchBlock(Player player, Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel serverLevel) || player.isCreative() || player.isSpectator() || !player.getMainHandItem().isEmpty()) {
            return;
        }

        MoreInteractionsConfig config = MoreInteractions.config();
        BlockState state = level.getBlockState(pos);
        if (state.is(ModTags.BURNS_WHEN_PUNCHED) && isLit(state)) {
            if (config.touchFire.enabled && config.touchFire.burnSeconds > 0 && !player.fireImmune()) {
                player.igniteForSeconds(config.touchFire.burnSeconds);
            }
        } else if (state.is(ModTags.HURTS_WHEN_PUNCHED) && hasThorns(state)) {
            if (config.touchCactus.enabled && config.touchCactus.damage > 0) {
                player.hurtServer(serverLevel, pricked(level, state), config.touchCactus.damage);
            }
        }
    }

    /** A campfire, or any other block with a "lit" state, only burns while it's lit. */
    private static boolean isLit(BlockState state) {
        return !state.hasProperty(BlockStateProperties.LIT) || state.getValue(BlockStateProperties.LIT);
    }

    /** A sweet berry bush that was just planted has no thorns yet, like when you walk through it. Anything else always pricks. */
    private static boolean hasThorns(BlockState state) {
        return !state.is(Blocks.SWEET_BERRY_BUSH) || state.getValue(SweetBerryBushBlock.AGE) > 0;
    }

    /** The vanilla damage, so the death message fits: a sweet berry bush pokes, anything else pricks like a cactus. */
    private static DamageSource pricked(Level level, BlockState state) {
        return state.is(Blocks.SWEET_BERRY_BUSH) ? level.damageSources().sweetBerryBush() : level.damageSources().cactus();
    }
}
