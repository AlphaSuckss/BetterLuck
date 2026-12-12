package dev.alphasucks.betterluck.mixin.farmersdelight;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.compat.farmersdelight.CuttingLuck;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.world.entity.player.Player;

@Pseudo
@Mixin(targets = "vectorwing.farmersdelight.common.crafting.ingredient.ChanceResult")
public abstract class FDChanceResultMixin
{
    @ModifyExpressionValue(method = "rollOutput", at = @At(value = "FIELD",
        target = "Lvectorwing/farmersdelight/common/crafting/ingredient/ChanceResult;chance:F"), require = 0)
    private float betterluck$luckBonus(float chance)
    {
        // Farmer's Delight rolls every output, including guaranteed ones (chance 1). Luck only touches the
        // chance-based ones, so bad luck can never take away a guaranteed output.
        if (chance >= 1.0f)
            return chance;
        Player player = CuttingLuck.current();
        if (player == null || !LuckMath.ready() || !BLConfig.FD_ENABLED.get())
            return chance;
        double bonus = LuckMath.signed(LuckMath.of(player), BLConfig.FD_CUTTING_PER_LUCK, BLConfig.FD_CUTTING_MAX);
        if (bonus != 0)
            LuckMath.debug("cutting board chance {} -> {} for {}", chance, chance + bonus, player.getScoreboardName());
        return (float) (chance + bonus);
    }
}
