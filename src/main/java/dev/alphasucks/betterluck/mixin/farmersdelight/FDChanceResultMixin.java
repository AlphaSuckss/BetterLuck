package dev.alphasucks.betterluck.mixin.farmersdelight;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.compat.farmersdelight.CuttingLuck;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.world.entity.player.Player;

@Pseudo
@Mixin(targets = "vectorwing.farmersdelight.common.crafting.ingredient.ChanceResult")
public abstract class FDChanceResultMixin
{
    @ModifyVariable(method = "rollOutput", at = @At(value = "STORE"), ordinal = 0, require = 0)
    private double betterluck$luckBonus(double fortuneBonus)
    {
        Player player = CuttingLuck.current();
        if (player == null || !LuckMath.ready() || !BLConfig.FD_ENABLED.get())
            return fortuneBonus;
        double bonus = LuckMath.signed(LuckMath.of(player), BLConfig.FD_CUTTING_PER_LUCK, BLConfig.FD_CUTTING_MAX);
        if (bonus != 0)
            LuckMath.debug("cutting board bonus {} -> {} for {}", fortuneBonus, fortuneBonus + bonus, player.getScoreboardName());
        return fortuneBonus + bonus;
    }
}
