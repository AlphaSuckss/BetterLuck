package dev.alphasucks.betterluck.mixin.remnants;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

@Pseudo
@Mixin(targets = "dev.obscuria.ancient_remnants.common.ResearchSystem")
public abstract class ResearchScrapMixin
{
    @ModifyExpressionValue(method = "dropExtraDeathLoot", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextFloat()F"), require = 0)
    private float betterluck$luckyScrap(float roll, @Local(argsOnly = true) LivingEntity dead)
    {
        if (!LuckMath.ready() || !BLConfig.REMNANTS_ENABLED.get() || !(dead.getLastHurtByMob() instanceof Player player))
            return roll;
        return (float) LuckMath.luckyRoll(roll, player, BLConfig.REMNANTS_SCRAP_PER_LUCK, BLConfig.REMNANTS_SCRAP_MAX, "Research Scrap");
    }
}
