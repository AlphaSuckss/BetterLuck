package dev.alphasucks.betterluck.mixin.arkane;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import dev.alphasucks.betterluck.compat.arkane.ArkaneLuck;

// AnforProcedure is the ancient amphora.
@Pseudo
@Mixin(targets = {
    "net.mcreator.arkanedomains.procedures.SeedsJarBlockDestroyedByPlayerProcedure",
    "net.mcreator.arkanedomains.procedures.AnforProcedure"})
public abstract class ArkaneJarDropsMixin
{
    @ModifyExpressionValue(method = "execute", at = @At(value = "INVOKE", target = "Ljava/lang/Math;random()D"), require = 0)
    private static double betterluck$luckyDrop(double roll)
    {
        return ArkaneLuck.roll(roll);
    }
}
