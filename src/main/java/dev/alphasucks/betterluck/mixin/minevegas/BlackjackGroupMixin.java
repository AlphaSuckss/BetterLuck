package dev.alphasucks.betterluck.mixin.minevegas;

import java.util.List;
import java.util.function.IntToDoubleFunction;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.compat.minevegas.GroupLuck;
import fr.minevegas.casino.BlackjackBias;
import fr.minevegas.casino.BlackjackShoe;

// Group blackjack and shared baccarat deal with no bias at all. With group luck noted for the round, a card for one
// hand is dealt with that player's luck, and a dealer's or shared card with everyone's.
@Pseudo
@Mixin(targets = "fr.minevegas.casino.BlackjackRound")
public abstract class BlackjackGroupMixin
{
    @Shadow
    @Final
    private List<?> seats;
    @Shadow
    @Final
    private List<Integer> dealer;
    @Shadow
    private int activeSeat;

    @WrapOperation(method = "deal(ZZ)V", at = @At(value = "INVOKE", target = "Lfr/minevegas/casino/BlackjackShoe;draw()I"), require = 0)
    private int betterluck$groupDeal(BlackjackShoe shoe, Operation<Integer> draw, @Local(argsOnly = true, ordinal = 0) boolean toDealer)
    {
        GroupLuck.Seats table = GroupLuck.seats(this);
        if (table == null || activeSeat >= seats.size())
            return draw.call(shoe);
        GroupLuck.ShoeDraw from = betterluck$shoe(shoe, draw);
        if (table.bets() != null)
        {
            // Baccarat: one shared hand, each player backing punto, banco or a tie.
            List<Integer> hand = GroupLuck.cards(seats.get(activeSeat));
            int[] bets = table.bets();
            return GroupLuck.drawFor(table, GroupLuck.all(bets.length), from,
                (seat, card) -> GroupLuck.baccarat(bets[seat], hand, dealer, toDealer, card));
        }
        int[] who = toDealer ? GroupLuck.all(Math.min(table.favour().length, seats.size())) : new int[] {activeSeat};
        return GroupLuck.drawFor(table, who, from, (seat, card) -> betterluck$value(seat, toDealer, card));
    }

    // The first card for every seat after the first is drawn straight from the shoe.
    @WrapOperation(method = "dealPlayers()V", at = @At(value = "INVOKE", target = "Lfr/minevegas/casino/BlackjackShoe;draw()I"), require = 0)
    private int betterluck$groupDealOthers(BlackjackShoe shoe, Operation<Integer> draw)
    {
        GroupLuck.Seats table = GroupLuck.seats(this);
        if (table == null || table.bets() != null)
            return draw.call(shoe);
        int seat = GroupLuck.nextBehind(seats);
        if (seat < 0)
            return draw.call(shoe);
        return GroupLuck.drawFor(table, new int[] {seat}, betterluck$shoe(shoe, draw), (s, card) -> betterluck$value(s, false, card));
    }

    private double betterluck$value(int seat, boolean toDealer, int card)
    {
        Object hand = seats.get(seat);
        return BlackjackBias.playerValue(GroupLuck.cards(hand), dealer, toDealer, GroupLuck.doubled(hand), card);
    }

    private static GroupLuck.ShoeDraw betterluck$shoe(BlackjackShoe shoe, Operation<Integer> draw)
    {
        return new GroupLuck.ShoeDraw()
        {
            @Override
            public Object shoe()
            {
                return shoe;
            }

            @Override
            public int draw()
            {
                return draw.call(shoe);
            }

            @Override
            public int drawFavouring(int percent, IntToDoubleFunction score)
            {
                return shoe.drawFavouring(percent, score);
            }
        };
    }
}
