package dev.alphasucks.betterluck.mixin.tensura;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.compat.tensura.TensuraLuck;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

@Pseudo
@Mixin(targets = "io.github.manasmods.tensura.ability.SkillHelper")
public abstract class TensuraLearningPenaltyMixin
{
    @ModifyExpressionValue(method = "applyLearningPenalty", at = @At(value = "FIELD",
        target = "Lio/github/manasmods/tensura/config/ability/AbilityConfig$Learning;failingPenaltyChance:D"), require = 0)
    private static double betterluck$luckyPenalty(double chance, @Local(argsOnly = true) LivingEntity learner)
    {
        Player player = TensuraLuck.player(learner, BLConfig.TENSURA_LEARNING);
        if (player == null)
            return chance;
        double share = TensuraLuck.value(player, BLConfig.TENSURA_LEARNING_PER_LUCK, BLConfig.TENSURA_LEARNING_MAX);
        if (share == 0)
            return chance;
        double changed = Math.min(1, chance * (1 - share));
        LuckMath.debug("Tensura learning penalty chance for {}: {} -> {}", player.getScoreboardName(), chance, changed);
        return changed;
    }
}
