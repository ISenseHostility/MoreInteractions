package tech.jarno.more_interactions.event;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import tech.jarno.more_interactions.interaction.BrickCracking;
import tech.jarno.more_interactions.interaction.BrokenToolDrops;
import tech.jarno.more_interactions.interaction.FeatherPlucking;
import tech.jarno.more_interactions.interaction.FoodPoisoning;
import tech.jarno.more_interactions.interaction.Hazards;
import tech.jarno.more_interactions.interaction.SwordShearing;
import tech.jarno.more_interactions.interaction.ToolDamage;

/**
 * Where the loader-specific event hooks hand over to the shared code.
 * The interaction methods run on both sides, so the client knows a click was used;
 * the game itself only changes on the server.
 */
public final class GameEvents {

    private GameEvents() {
    }

    /** A player right-clicked an entity. A result other than PASS means the click was used. */
    public static InteractionResult onEntityInteract(Player player, Level level, InteractionHand hand, Entity target) {
        if (player.isSpectator()) {
            return InteractionResult.PASS;
        }
        InteractionResult result = SwordShearing.onInteract(player, level, hand, target);
        if (result == InteractionResult.PASS) {
            result = FeatherPlucking.onInteract(player, level, hand, target);
        }
        return result;
    }

    /** A player right-clicked a block. A result other than PASS means the click was used. */
    public static InteractionResult onUseBlock(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
        return BrickCracking.onUseBlock(player, level, hand, hit);
    }

    /** A player started to break (punched) a block. */
    public static void onPunchBlock(Player player, Level level, BlockPos pos) {
        Hazards.onPunchBlock(player, level, pos);
    }

    /** An entity finished using (eating, drinking) an item. {@code used} is a copy of the item before it was used. */
    public static void onItemUseFinished(LivingEntity entity, ItemStack used) {
        if (!entity.level().isClientSide() && entity instanceof Player player) {
            FoodPoisoning.onFoodEaten(player, used);
        }
    }

    /** A player's tool or armor broke. {@code tool} is a copy of what broke, taken before it did. */
    public static void onToolBroken(Player player, ItemStack tool) {
        if (!ToolDamage.isDamagingTool()) {
            BrokenToolDrops.onToolBroken(player, tool);
        }
    }

    /** A server (dedicated, or singleplayer's own) is starting, with every block registered and the config loaded. */
    public static void onServerStarting() {
        BrickCracking.loadBricks();
        BrokenToolDrops.loadOverrides();
        FeatherPlucking.reset();
    }
}
