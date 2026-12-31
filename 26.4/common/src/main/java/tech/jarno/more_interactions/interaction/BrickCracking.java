package tech.jarno.more_interactions.interaction;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import tech.jarno.more_interactions.ModTags;
import tech.jarno.more_interactions.MoreInteractions;
import tech.jarno.more_interactions.MoreInteractionsConfig;

import java.util.List;

/** Right-click bricks with a pickaxe to crack them. */
public final class BrickCracking {

    private static final PairSetting<Block> BRICKS =
            new PairSetting<>("crackBricks.bricks", "<block> -> <cracked block>", "block", BuiltInRegistries.BLOCK);

    private BrickCracking() {
    }

    public static InteractionResult onUseBlock(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
        MoreInteractionsConfig.CrackBricks config = MoreInteractions.config().crackBricks;
        ItemStack stack = player.getItemInHand(hand);
        if (!config.enabled || player.isSpectator() || !ModTags.isPickaxe(stack)) {
            return InteractionResult.PASS;
        }

        BlockPos pos = hit.getBlockPos();
        Direction face = hit.getDirection();
        BlockState state = level.getBlockState(pos);
        Block cracked = crackedVersionOf(state.getBlock(), config.bricks);
        // A torch, block, item frame, shield or food in the other hand is used as usual; sneak to crack instead.
        if (cracked == null || OtherHand.usedOnBlock(player, hand)) {
            return InteractionResult.PASS;
        }
        // Respects adventure mode and spawn protection, like placing or breaking a block would.
        if (!level.mayInteract(player, pos) || !player.mayUseItemAt(pos.relative(face), face, stack)) {
            return InteractionResult.PASS;
        }

        if (level instanceof ServerLevel serverLevel) {
            BlockState crackedState = cracked.withPropertiesOf(state);
            serverLevel.setBlock(pos, crackedState, Block.UPDATE_ALL);
            serverLevel.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);

            BlockSoundSet sounds = state.getSounds(serverLevel);
            sounds.breakSound().ifPresent(sound -> serverLevel.playSound(null, pos, sound.value(), SoundSource.BLOCKS, (sounds.volume() + 1.0f) / 2.0f, sounds.pitch() * 0.8f));
            Vec3 at = Vec3.atCenterOf(pos).add(face.getStepX() * 0.55, face.getStepY() * 0.55, face.getStepZ() * 0.55);
            serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), at.x, at.y, at.z, 12, 0.2, 0.2, 0.2, 0.05);

            ToolDamage.damage(player, hand);
        }
        return InteractionResult.SUCCESS;
    }

    /**
     * Reads the crackBricks.bricks setting when the server starts, so mistakes in it are logged right away
     * instead of at the first click with a pickaxe.
     */
    public static void loadBricks() {
        BRICKS.pairs(MoreInteractions.config().crackBricks.bricks);
    }

    /** The block {@code block} cracks into, or null if it can't be cracked. */
    private static Block crackedVersionOf(Block block, List<String> entries) {
        return BRICKS.pairs(entries).get(block);
    }
}
