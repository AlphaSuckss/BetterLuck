package dev.alphasucks.betterluck.mixin.minevegas;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.compat.minevegas.CasinoLuck;
import net.minecraft.server.level.ServerPlayer;

@Pseudo
@Mixin(targets = "fr.minevegas.casino.PokerTableBlockEntity")
public abstract class PokerMixin
{
    @ModifyExpressionValue(method = "beginRound",
        at = @At(value = "INVOKE", target = "Lfr/minevegas/casino/CasinoSettings;bias(Lnet/minecraft/world/level/block/entity/BlockEntity;)I"),
        require = 0)
    private int betterluck$luckyBias(int bias, @Local(argsOnly = true) ServerPlayer player)
    {
        return CasinoLuck.adjustBias(CasinoLuck.CardGame.POKER, bias, player);
    }
}
