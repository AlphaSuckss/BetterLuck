package dev.alphasucks.betterluck.mixin.tensura;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.compat.tensura.TensuraLuck;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.world.entity.LivingEntity;

@Pseudo
@Mixin(targets = "io.github.manasmods.tensura.ability.magic.summon.SummonOtherworlderMagic")
public abstract class TensuraSummonOtherworlderMixin
{
    @ModifyExpressionValue(method = "addAdditionalSummonData", at = {
        @At(value = "FIELD", target = "Lio/github/manasmods/tensura/config/ability/magic/SummoningMagicConfig$SummonOtherworlder;failChance:F"),
        @At(value = "FIELD", target = "Lio/github/manasmods/tensura/config/ability/magic/SummoningMagicConfig$SummonOtherworlder;failChanceMastered:F")},
        require = 0)
    private float betterluck$luckyOtherworlder(float failChance, @Local(argsOnly = true, ordinal = 0) LivingEntity caster)
    {
        // Points taken off a fail chance: the opposite sign of a success chance.
        return (float) (1 - TensuraLuck.addPoints(1 - failChance, caster, BLConfig.TENSURA_SUMMONING, BLConfig.TENSURA_SUMMON_PER_LUCK,
            BLConfig.TENSURA_SUMMON_MAX, 0.01, "otherworlder summon success chance"));
    }
}
