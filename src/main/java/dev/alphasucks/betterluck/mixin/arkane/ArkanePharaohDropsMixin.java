package dev.alphasucks.betterluck.mixin.arkane;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import dev.alphasucks.betterluck.compat.arkane.ArkaneLuck;

// The rolls after these choose one item or another, so making one likelier would cost the other.
@Pseudo
@Mixin(targets = "net.mcreator.arkanedomains.procedures.CursedPharaohEntityDiesProcedure")
public abstract class ArkanePharaohDropsMixin
{
    @ModifyExpressionValue(method = "execute", at = @At(value = "INVOKE", target = "Ljava/lang/Math;random()D"),
        slice = @Slice(to = @At(value = "INVOKE", target = "Ljava/lang/Math;random()D", ordinal = 6)), require = 0)
    private static double betterluck$luckyDrop(double roll)
    {
        return ArkaneLuck.roll(roll);
    }
}
