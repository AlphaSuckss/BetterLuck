package dev.alphasucks.betterluck.mixin.minevegas;

import java.util.List;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.alphasucks.betterluck.compat.minevegas.TableLuck;
import fr.minevegas.casino.BlackjackBias;
import fr.minevegas.casino.BlackjackShoe;

// Before each blackjack or baccarat card, lean the top of the shoe for the players the card matters to.
@Pseudo
@Mixin(targets = "fr.minevegas.casino.BlackjackRound")
public abstract class BlackjackRoundLuckMixin
{
    @Shadow
    @Final
    private BlackjackShoe shoe;
    @Shadow
    @Final
    private List<?> seats;
    @Shadow
    @Final
    private List<Integer> dealer;
    @Shadow
    private int activeSeat;

    @Inject(method = "deal(ZZ)V", at = @At("HEAD"), require = 0)
    private void betterluck$lean(boolean toDealer, boolean faceUp, CallbackInfo ci)
    {
        TableLuck.Seats table = TableLuck.seats(this);
        if (table == null || activeSeat >= seats.size())
            return;
        if (table.bets() != null)
        {
            // Baccarat: one hand for everyone, each player backing punto, banco or a tie.
            List<Integer> hand = TableLuck.cards(seats.get(activeSeat));
            int[] bets = table.bets();
            TableLuck.leanNext(table, shoe, TableLuck.all(bets.length), (seat, card) -> TableLuck.baccarat(bets[seat], hand, dealer, toDealer, card));
            return;
        }
        int[] who = toDealer ? TableLuck.all(Math.min(table.lean().length, seats.size())) : new int[] {activeSeat};
        TableLuck.leanNext(table, shoe, who, (seat, card) -> betterluck$value(seat, toDealer, card));
    }

    // In a group round, the first card for every seat after the first is drawn straight from the shoe.
    @Inject(method = "dealPlayers()V", at = @At(value = "INVOKE", target = "Lfr/minevegas/casino/BlackjackShoe;draw()I"), require = 0)
    private void betterluck$leanOthers(CallbackInfo ci)
    {
        TableLuck.Seats table = TableLuck.seats(this);
        if (table == null || table.bets() != null)
            return;
        int seat = TableLuck.nextBehind(seats);
        if (seat >= 0)
            TableLuck.leanNext(table, shoe, new int[] {seat}, (s, card) -> betterluck$value(s, false, card));
    }

    private double betterluck$value(int seat, boolean toDealer, int card)
    {
        Object hand = seats.get(seat);
        return BlackjackBias.playerValue(TableLuck.cards(hand), dealer, toDealer, TableLuck.doubled(hand), card);
    }
}
