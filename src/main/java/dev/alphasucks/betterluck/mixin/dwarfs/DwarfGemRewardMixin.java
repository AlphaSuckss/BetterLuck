package dev.alphasucks.betterluck.mixin.dwarfs;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

// A dwarf pays for the gem it asked for from one of three lists, by how rare the gem is (1 to 3).
@Pseudo
@Mixin(targets = "net.nyra.dwarfstyranny.gemrequest.DwarfGemRequestSystem")
public abstract class DwarfGemRewardMixin
{
    @Unique
    private static double betterluck$luck;

    @WrapOperation(method = "onEntityInteract", at = @At(value = "INVOKE",
        target = "Lnet/nyra/dwarfstyranny/gemrequest/DwarfGemRequestSystem;getRandomReward(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/util/RandomSource;I)Lnet/minecraft/world/item/ItemStack;"),
        require = 0)
    private static ItemStack betterluck$luckyReward(ServerLevel level, RandomSource random, int tier, Operation<ItemStack> original,
        @Local(argsOnly = true) PlayerInteractEvent.EntityInteractSpecific event)
    {
        if (!LuckMath.ready() || !BLConfig.DWARFS_ENABLED.get() || !BLConfig.DWARFS_REQUESTS.get())
            return original.call(level, random, tier);
        betterluck$luck = LuckMath.signed(LuckMath.of(event.getEntity()), BLConfig.DWARFS_REQUEST_PER_LUCK, BLConfig.DWARFS_REQUEST_MAX);
        try
        {
            int paid = tier;
            if (betterluck$luck != 0 && random.nextDouble() < Math.abs(betterluck$luck))
                paid = Mth.clamp(tier + (betterluck$luck > 0 ? 1 : -1), 1, 3);
            ItemStack reward = original.call(level, random, paid);
            if (paid == tier)
                return reward;
            LuckMath.debug("dwarf gem reward for {}: list {} instead of {}, {}", event.getEntity().getScoreboardName(), paid, tier, reward);
            // A datapack may leave a list empty.
            return reward.isEmpty() ? original.call(level, random, tier) : reward;
        }
        finally
        {
            betterluck$luck = 0;
        }
    }

    // The second number drawn is the amount, from the reward's lowest to its highest.
    @WrapOperation(method = "getRandomReward", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(I)I", ordinal = 1), require = 0)
    private static int betterluck$luckyAmount(RandomSource random, int bound, Operation<Integer> original)
    {
        int roll = original.call(random, bound);
        double share = betterluck$luck;
        return share == 0 ? roll : roll + (int) Math.round(share > 0 ? (bound - 1 - roll) * share : roll * share);
    }
}
