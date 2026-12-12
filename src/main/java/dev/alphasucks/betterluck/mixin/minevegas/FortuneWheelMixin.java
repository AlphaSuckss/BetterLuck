package dev.alphasucks.betterluck.mixin.minevegas;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.compat.minevegas.CasinoLuck;
import net.minecraft.server.level.ServerPlayer;

@Pseudo
// MineVegas 1.0.x used the fr.mehdi.roulette package; 1.1 moved everything to fr.minevegas.casino.
@Mixin(targets = {"fr.mehdi.roulette.FortuneWheelBlockEntity", "fr.minevegas.casino.FortuneWheelBlockEntity"})
public abstract class FortuneWheelMixin
{
    @ModifyExpressionValue(method = "start(Lnet/minecraft/server/level/ServerPlayer;I)V",
        at = {
            @At(value = "INVOKE", target = "Lfr/mehdi/roulette/CasinoSettings;chance(Lnet/minecraft/world/level/block/entity/BlockEntity;)I"),
            @At(value = "INVOKE", target = "Lfr/minevegas/casino/CasinoSettings;chance(Lnet/minecraft/world/level/block/entity/BlockEntity;)I")
        },
        require = 0)
    private int betterluck$luckyChance(int chance, @Local(argsOnly = true) ServerPlayer player)
    {
        return CasinoLuck.adjustChance(CasinoLuck.Game.WHEEL, chance, player);
    }
}
