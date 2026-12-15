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

// After Everflame Core's Texas Hold'em deals the hole cards, give luckier players their second deal.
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
    private void betterluck$secondDeal(Random random, int smallBlind, int bigBlind, CallbackInfo ci)
    {
        HoldemLuck.afterDeal((HoldemGame) (Object) this, deck, deckPos, random);
    }
}
