package dev.alphasucks.betterluck.mixin.everflame;

import java.util.Random;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.alphasucks.betterluck.compat.everflame.HoldemLuck;
import dev.alphasucks.everflamecore.casino.holdem.HoldemGame;

// Leans Everflame Core's Texas Hold'em deal: the hole cards once they're dealt, each board card before it's dealt.
@Pseudo
@Mixin(targets = "dev.alphasucks.everflamecore.casino.holdem.HoldemGame")
public abstract class HoldemDealMixin
{
    @Shadow
    @Final
    private int[] deck;
    @Shadow
    private int deckPos;

    @Inject(method = "startHand(Ljava/util/Random;II)V", at = @At("TAIL"), require = 0)
    private void betterluck$leanHoleCards(Random random, int smallBlind, int bigBlind, CallbackInfo ci)
    {
        HoldemLuck.afterDeal((HoldemGame) (Object) this, deck, deckPos, random);
    }

    @Inject(method = "deal(ILdev/alphasucks/everflamecore/casino/holdem/HoldemGame$Phase;Ljava/lang/String;)V", at = @At("HEAD"), require = 0)
    private void betterluck$leanBoard(int count, HoldemGame.Phase next, String label, CallbackInfo ci)
    {
        HoldemLuck.beforeBoard((HoldemGame) (Object) this, deck, deckPos, count);
    }
}
