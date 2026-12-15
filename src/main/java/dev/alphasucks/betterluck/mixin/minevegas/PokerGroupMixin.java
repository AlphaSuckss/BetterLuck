package dev.alphasucks.betterluck.mixin.minevegas;

import java.util.List;
import java.util.function.IntToDoubleFunction;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import dev.alphasucks.betterluck.compat.minevegas.GroupLuck;
import fr.minevegas.casino.BlackjackShoe;
import fr.minevegas.casino.PokerBias;

// Group poker (Casino Hold'em against the dealer) deals with no bias. With group luck noted for the round, each
// player's own cards use their luck, and the dealer's cards and the board weigh everyone's.
@Pseudo
@Mixin(targets = "fr.minevegas.casino.PokerRound")
public abstract class PokerGroupMixin
{
    @Shadow
    @Final
    private List<?> seats;
    @Shadow
    @Final
    private List<Integer> dealer;
    @Shadow
    @Final
    private List<Integer> board;

    // PokerRound's Target enum is private, so remember which one this deal is for: 0 player, 1 dealer, 2 board.
    @Unique
    private int betterluck$target;

    @Inject(method = "deal(Lfr/minevegas/casino/PokerRound$Target;)V", at = @At("HEAD"), require = 0)
    private void betterluck$noteTarget(@Coerce Enum<?> target, CallbackInfo ci)
    {
        betterluck$target = target.ordinal();
    }

    @WrapOperation(method = "deal(Lfr/minevegas/casino/PokerRound$Target;)V",
        at = @At(value = "INVOKE", target = "Lfr/minevegas/casino/BlackjackShoe;draw()I", ordinal = 0), require = 0)
    private int betterluck$groupDeal(BlackjackShoe shoe, Operation<Integer> draw)
    {
        GroupLuck.Seats table = GroupLuck.seats(this);
        if (table == null || seats.isEmpty())
            return draw.call(shoe);
        int target = betterluck$target;
        int[] who = target == 0 ? new int[] {0} : GroupLuck.all(Math.min(table.favour().length, seats.size()));
        return GroupLuck.drawFor(table, who, betterluck$shoe(shoe, draw), (seat, card) -> betterluck$value(seat, target, card));
    }

    @WrapOperation(method = "deal(Lfr/minevegas/casino/PokerRound$Target;)V",
        at = @At(value = "INVOKE", target = "Lfr/minevegas/casino/BlackjackShoe;draw()I", ordinal = 1), require = 0)
    private int betterluck$groupDealOthers(BlackjackShoe shoe, Operation<Integer> draw)
    {
        GroupLuck.Seats table = GroupLuck.seats(this);
        int seat = table == null ? -1 : GroupLuck.nextBehind(seats);
        if (seat < 0)
            return draw.call(shoe);
        return GroupLuck.drawFor(table, new int[] {seat}, betterluck$shoe(shoe, draw), (s, card) -> betterluck$value(s, 0, card));
    }

    private double betterluck$value(int seat, int target, int card)
    {
        return PokerBias.playerValue(GroupLuck.cards(seats.get(seat)), dealer, board, target, card);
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
