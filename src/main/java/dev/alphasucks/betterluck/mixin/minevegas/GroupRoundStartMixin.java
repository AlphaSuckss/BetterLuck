package dev.alphasucks.betterluck.mixin.minevegas;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.alphasucks.betterluck.compat.minevegas.CasinoLuck;
import dev.alphasucks.betterluck.compat.minevegas.GroupLuck;
import net.minecraft.server.level.ServerLevel;

// When a card table starts a group round, note each seated player's luck for that round.
@Pseudo
@Mixin(targets = {"fr.minevegas.casino.BlackjackTableBlockEntity", "fr.minevegas.casino.PokerTableBlockEntity"})
public abstract class GroupRoundStartMixin
{
    @Inject(method = "startGroupRound(Lnet/minecraft/server/level/ServerLevel;)V", at = @At("TAIL"), require = 0)
    private void betterluck$groupLuck(ServerLevel server, CallbackInfo ci)
    {
        CasinoLuck.CardGame game = getClass().getName().endsWith("PokerTableBlockEntity") ? CasinoLuck.CardGame.POKER
            : CasinoLuck.isBaccarat(this) ? CasinoLuck.CardGame.BACCARAT : CasinoLuck.CardGame.BLACKJACK;
        GroupLuck.startCardRound(this, server, game);
    }
}
