package dev.alphasucks.betterluck.mixin.aquaculture;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.world.entity.projectile.FishingHook;

@Pseudo
@Mixin(targets = "com.teammetallurgy.aquaculture.entity.AquaFishingBobberEntity")
public abstract class AquaDoubleHookMixin
{
    @ModifyExpressionValue(method = "retrieve", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextDouble()D"), require = 0)
    private double betterluck$luckyDoubleCatch(double roll)
    {
        if (!LuckMath.ready() || !BLConfig.AQUA_DOUBLE_HOOK.get())
            return roll;
        return LuckMath.luckyRoll(roll, ((FishingHook) (Object) this).getPlayerOwner(), BLConfig.AQUA_DOUBLE_HOOK_PER_LUCK,
            BLConfig.AQUA_DOUBLE_HOOK_MAX, "double catch");
    }
}
