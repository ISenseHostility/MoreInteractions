package tech.jarno.more_interactions.interaction;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import tech.jarno.more_interactions.MoreInteractions;
import tech.jarno.more_interactions.MoreInteractionsConfig;

/** Punching fire or a cactus with your bare hand hurts. */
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
        if (state.is(BlockTags.FIRE)) {
            if (config.touchFire.enabled && config.touchFire.burnSeconds > 0 && !player.fireImmune()) {
                player.igniteForSeconds(config.touchFire.burnSeconds);
            }
        } else if (state.is(Blocks.CACTUS)) {
            if (config.touchCactus.enabled && config.touchCactus.damage > 0) {
                player.hurtServer(serverLevel, level.damageSources().cactus(), config.touchCactus.damage);
            }
        }
    }
}
