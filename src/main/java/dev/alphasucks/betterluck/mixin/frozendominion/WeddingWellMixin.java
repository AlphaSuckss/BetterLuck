package dev.alphasucks.betterluck.mixin.frozendominion;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

@Pseudo
@Mixin(targets = "com.jastkub.frozenfortress.event.WeddingWell")
public abstract class WeddingWellMixin
{
    @Unique
    private static Player betterluck$wisher;

    @WrapOperation(method = "answer", at = @At(value = "INVOKE",
        target = "Lcom/jastkub/frozenfortress/event/WeddingWell;prize(Lnet/minecraft/nbt/CompoundTag;Lnet/minecraft/util/RandomSource;)Lnet/minecraft/world/item/ItemStack;"),
        require = 0)
    private static ItemStack betterluck$wish(CompoundTag kept, RandomSource random, Operation<ItemStack> original, @Local Player player)
    {
        betterluck$wisher = player;
        try
        {
            return original.call(kept, random);
        }
        finally
        {
            betterluck$wisher = null;
        }
    }

    // The well lists its prizes from commonest to rarest, so a higher draw is a rarer prize.
    @WrapOperation(method = "prize", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(I)I"), require = 0)
    private static int betterluck$luckyPrize(RandomSource random, int total, Operation<Integer> original)
    {
        int draw = original.call(random, total);
        if (betterluck$wisher == null || !LuckMath.ready() || !BLConfig.FROZEN_DOMINION_ENABLED.get() || !BLConfig.FROZEN_WEDDING_WELL.get())
            return draw;
        double chance = LuckMath.signed(LuckMath.of(betterluck$wisher), BLConfig.FROZEN_WELL_PER_LUCK, BLConfig.FROZEN_WELL_MAX);
        if (chance == 0 || random.nextDouble() >= Math.abs(chance))
            return draw;
        int second = original.call(random, total);
        LuckMath.debug("Wedding Well for {}: drew {} and {} of {}", betterluck$wisher.getScoreboardName(), draw, second, total);
        return chance > 0 ? Math.max(draw, second) : Math.min(draw, second);
    }
}
