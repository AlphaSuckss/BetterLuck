package dev.alphasucks.betterluck.mixin.arkane;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import dev.alphasucks.betterluck.compat.arkane.ArkaneLuck;

// The last two rolls are for mobs hiding in the jar, not loot.
@Pseudo
@Mixin(targets = "net.mcreator.arkanedomains.procedures.AncientJarBlockDestroyedByPlayerProcedure")
public abstract class ArkaneAncientJarDropsMixin
{
    @ModifyExpressionValue(method = "execute", at = @At(value = "INVOKE", target = "Ljava/lang/Math;random()D"),
        slice = @Slice(to = @At(value = "INVOKE", target = "Ljava/lang/Math;random()D", ordinal = 12)), require = 0)
    private static double betterluck$luckyDrop(double roll)
    {
        return ArkaneLuck.roll(roll);
    }
}
