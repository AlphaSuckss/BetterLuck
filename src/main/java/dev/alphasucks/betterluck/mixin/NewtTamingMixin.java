package dev.alphasucks.betterluck.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.PetTaming;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

// Honeycomb tames a newt on a roll under 0.3.
@Pseudo
@Mixin(targets = "the_great_outdoors.procedures.NewtRightClickedOnEntityProcedure")
public abstract class NewtTamingMixin
{
    @ModifyExpressionValue(method = "execute", at = @At(value = "INVOKE", target = "Ljava/lang/Math;random()D"), require = 0)
    private static double betterluck$luckyTaming(double roll, @Local(argsOnly = true, ordinal = 0) Entity newt,
        @Local(argsOnly = true, ordinal = 1) Entity user)
    {
        int tamed = roll < 0.3 ? 0 : 1;
        int lucky = user instanceof Player player ? PetTaming.roll(tamed, newt, player) : tamed;
        return lucky == tamed ? roll : lucky;
    }
}
