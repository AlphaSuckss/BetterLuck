package dev.alphasucks.betterluck.mixin.tensura;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.compat.tensura.TensuraLuck;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.world.entity.player.Player;

@Pseudo
@Mixin(targets = "io.github.manasmods.tensura.menu.ReincarnationMenu")
public abstract class TensuraReincarnationMixin
{
    @ModifyExpressionValue(method = "randomUniqueSkill", at = @At(value = "FIELD",
        target = "Lio/github/manasmods/tensura/config/ReincarnationConfig$Skills;additionalUniqueChance:D"), require = 0)
    private static double betterluck$luckyUnique(double chance, @Local(argsOnly = true) Player player)
    {
        if (chance >= 100)
            return chance;
        return Math.min(99.9, TensuraLuck.addPoints(chance, player, BLConfig.TENSURA_REINCARNATION, BLConfig.TENSURA_UNIQUE_PER_LUCK,
            BLConfig.TENSURA_UNIQUE_MAX, 1, "bonus unique skill chance"));
    }
}
