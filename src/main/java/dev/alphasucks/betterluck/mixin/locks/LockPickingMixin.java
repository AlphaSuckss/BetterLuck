package dev.alphasucks.betterluck.mixin.locks;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import melonslise.locks.common.container.LockPickingContainer;
import melonslise.locks.common.container.LockPickingPolicy.PinOutcome;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

@Mixin(LockPickingContainer.class)
public abstract class LockPickingMixin
{
    @WrapOperation(method = "wearPick",
        at = @At(value = "INVOKE", target = "Lmelonslise/locks/common/item/LockPickItem;damagePick(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;I)Z"),
        require = 0)
    private boolean betterluck$luckyWear(ItemStack pick, Player player, InteractionHand hand, int wear, Operation<Boolean> original)
    {
        if (!LuckMath.ready() || !BLConfig.LOCKS_ENABLED.get())
            return original.call(pick, player, hand, wear);
        double luck = LuckMath.of(player);
        RandomSource random = player.getRandom();
        double free = !BLConfig.LOCKS_FREE_PIN.get() ? 0 : LuckMath.signed(luck, BLConfig.LOCKS_FREE_PIN_PER_LUCK, BLConfig.LOCKS_FREE_PIN_MAX);
        if (free > 0 && random.nextDouble() < free)
        {
            LuckMath.debug("locks: free wrong pin for {}", player.getScoreboardName());
            return false;
        }
        // Only ever used to forgive: Unbreaking might have saved the pick anyway, which costs the player nothing.
        boolean couldBreak = pick.getDamageValue() + wear >= pick.getMaxDamage();
        double save = !BLConfig.LOCKS_BREAK_SAVE.get() ? 0 : LuckMath.positive(luck, BLConfig.LOCKS_BREAK_SAVE_PER_LUCK, BLConfig.LOCKS_BREAK_SAVE_MAX);
        if (couldBreak && save > 0 && random.nextDouble() < save)
        {
            LuckMath.debug("locks: pick break forgiven for {}", player.getScoreboardName());
            return false;
        }
        if (free < 0 && random.nextDouble() < -free)
        {
            LuckMath.debug("locks: bad luck doubles wear for {}", player.getScoreboardName());
            wear *= 2;
        }
        return original.call(pick, player, hand, wear);
    }

    @ModifyExpressionValue(method = "tryPin",
        at = @At(value = "INVOKE", target = "Lmelonslise/locks/common/container/LockPickingPolicy;resolve(Lmelonslise/locks/common/container/LockPickingMode;ZZ)Lmelonslise/locks/common/container/LockPickingPolicy$PinOutcome;"),
        require = 0)
    private PinOutcome betterluck$luckyItemless(PinOutcome outcome)
    {
        if (outcome != PinOutcome.WRONG_RESET || !LuckMath.ready() || !BLConfig.LOCKS_ENABLED.get())
            return outcome;
        Player player = ((LockPickingContainer) (Object) this).player;
        double keep = !BLConfig.LOCKS_KEEP_PROGRESS.get() ? 0 : LuckMath.positive(LuckMath.of(player), BLConfig.LOCKS_KEEP_PROGRESS_PER_LUCK, BLConfig.LOCKS_KEEP_PROGRESS_MAX);
        if (player != null && keep > 0 && player.getRandom().nextDouble() < keep)
        {
            LuckMath.debug("locks: itemless progress kept for {}", player.getScoreboardName());
            return PinOutcome.WRONG_CONTINUE;
        }
        return outcome;
    }
}
