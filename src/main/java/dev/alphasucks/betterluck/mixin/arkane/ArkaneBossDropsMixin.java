package dev.alphasucks.betterluck.mixin.arkane;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import dev.alphasucks.betterluck.compat.arkane.ArkaneLuck;

@Pseudo
@Mixin(targets = {
    "net.mcreator.arkanedomains.procedures.DarkShamanEntityDiesProcedure",
    "net.mcreator.arkanedomains.procedures.SavageDruidEntityDiesProcedure",
    "net.mcreator.arkanedomains.procedures.WarlockEntityDiesProcedure"})
public abstract class ArkaneBossDropsMixin
{
    @ModifyExpressionValue(method = "execute", at = @At(value = "INVOKE", target = "Ljava/lang/Math;random()D"), require = 0)
    private static double betterluck$luckyDrop(double roll)
    {
        return ArkaneLuck.roll(roll);
    }
}
