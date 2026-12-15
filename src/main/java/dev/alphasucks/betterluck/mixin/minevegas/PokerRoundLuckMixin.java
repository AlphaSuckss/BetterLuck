package dev.alphasucks.betterluck.mixin.minevegas;

import java.util.List;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.alphasucks.betterluck.compat.minevegas.TableLuck;
import fr.minevegas.casino.BlackjackShoe;
import fr.minevegas.casino.PokerBias;

// Before each Casino Hold'em card, lean the top of the shoe: a card for a player's hand by their luck, the dealer's
// cards and the board by everyone's.
@Pseudo
@Mixin(targets = "fr.minevegas.casino.PokerRound")
public abstract class PokerRoundLuckMixin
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
    @Final
    private List<Integer> board;

    // PokerRound's Target enum is private: 0 player, 1 dealer, 2 board.
    @Inject(method = "deal(Lfr/minevegas/casino/PokerRound$Target;)V", at = @At("HEAD"), require = 0)
    private void betterluck$lean(@Coerce Enum<?> target, CallbackInfo ci)
    {
        TableLuck.Seats table = TableLuck.seats(this);
        if (table == null || seats.isEmpty())
            return;
        int to = target.ordinal();
        int[] who = to == 0 ? new int[] {0} : TableLuck.all(Math.min(table.lean().length, seats.size()));
        TableLuck.leanNext(table, shoe, who, (seat, card) -> PokerBias.playerValue(TableLuck.cards(seats.get(seat)), dealer, board, to, card));
    }

    // In a group round, the other seats' cards are drawn straight from the shoe.
    @Inject(method = "deal(Lfr/minevegas/casino/PokerRound$Target;)V",
        at = @At(value = "INVOKE", target = "Lfr/minevegas/casino/BlackjackShoe;draw()I", ordinal = 1), require = 0)
    private void betterluck$leanOthers(@Coerce Enum<?> target, CallbackInfo ci)
    {
        TableLuck.Seats table = TableLuck.seats(this);
        int seat = table == null ? -1 : TableLuck.nextBehind(seats);
        if (seat >= 0)
            TableLuck.leanNext(table, shoe, new int[] {seat},
                (s, card) -> PokerBias.playerValue(TableLuck.cards(seats.get(s)), dealer, board, 0, card));
    }
}
