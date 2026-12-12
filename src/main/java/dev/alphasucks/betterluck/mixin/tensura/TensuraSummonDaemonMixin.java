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
@Mixin(targets = "io.github.manasmods.tensura.ability.magic.summon.SummonDaemonMagic")
public abstract class TensuraSummonDaemonMixin
{
    @ModifyExpressionValue(method = "startSummoning", at = {
        @At(value = "FIELD", target = "Lio/github/manasmods/tensura/config/ability/magic/SummoningMagicConfig$SummonDaemon;archChance:F"),
        @At(value = "FIELD", target = "Lio/github/manasmods/tensura/config/ability/magic/SummoningMagicConfig$SummonDaemon;greaterChance:F")},
        require = 0)
    private float betterluck$luckyDaemon(float chance, @Local(argsOnly = true) LivingEntity caster)
    {
        return (float) TensuraLuck.addPoints(chance, caster, BLConfig.TENSURA_SUMMONING, BLConfig.TENSURA_SUMMON_PER_LUCK, BLConfig.TENSURA_SUMMON_MAX,
            0.01, "daemon summon chance");
    }
}
