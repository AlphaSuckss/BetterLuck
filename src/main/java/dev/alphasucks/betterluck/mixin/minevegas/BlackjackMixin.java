package dev.alphasucks.betterluck.mixin.minevegas;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.compat.minevegas.CasinoLuck;
import net.minecraft.server.level.ServerPlayer;

@Pseudo
@Mixin(targets = {"fr.mehdi.roulette.BlackjackTableBlockEntity", "fr.minevegas.casino.BlackjackTableBlockEntity"})
public abstract class BlackjackMixin
{
    @ModifyExpressionValue(method = "beginRound",
        at = {
            @At(value = "INVOKE", target = "Lfr/mehdi/roulette/CasinoSettings;bias(Lnet/minecraft/world/level/block/entity/BlockEntity;)I"),
            @At(value = "INVOKE", target = "Lfr/minevegas/casino/CasinoSettings;bias(Lnet/minecraft/world/level/block/entity/BlockEntity;)I")
        },
        require = 0)
    private int betterluck$luckyBias(int bias, @Local(argsOnly = true) ServerPlayer player)
    {
        CasinoLuck.CardGame game = CasinoLuck.isBaccarat(this) ? CasinoLuck.CardGame.BACCARAT : CasinoLuck.CardGame.BLACKJACK;
        return CasinoLuck.adjustBias(game, bias, player);
    }
}
