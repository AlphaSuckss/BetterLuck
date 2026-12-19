package dev.alphasucks.betterluck.mixin.echoes;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

@Pseudo
@Mixin(targets = "net.vayns.echoesofhorizon.procedures.CrabTrapOnBlockRightClickedProcedure")
public abstract class CrabTrapMixin
{
    // Under 5 is a Triton, up to 75 a crab, and the rest a tropical fish.
    @WrapOperation(method = "execute", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;nextInt(Lnet/minecraft/util/RandomSource;II)I"), require = 0)
    private static int betterluck$luckyTrap(RandomSource random, int min, int max, Operation<Integer> original, @Local(argsOnly = true) Entity user)
    {
        int first = original.call(random, min, max);
        if (!(user instanceof Player player) || player.level().isClientSide() || !LuckMath.ready() || !BLConfig.ECHOES_ENABLED.get()
            || !BLConfig.ECHOES_CRAB_TRAP.get())
            return first;
        double chance = LuckMath.signed(LuckMath.of(player), BLConfig.ECHOES_TRITON_PER_LUCK, BLConfig.ECHOES_TRITON_MAX);
        boolean triton = first < 5;
        if (chance == 0 || triton == chance > 0 || player.getRandom().nextDouble() >= Math.abs(chance))
            return first;
        int second = original.call(random, min, max);
        // Good luck only ever swaps a catch for a Triton, so crabs and fish keep their own odds.
        if (!triton && second >= 5)
            return first;
        LuckMath.debug("crab trap for {}: {} -> {}", player.getScoreboardName(), first, second);
        return second;
    }
}
