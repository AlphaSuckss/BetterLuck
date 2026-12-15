package dev.alphasucks.betterluck.compat.everflame;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import dev.alphasucks.everflamecore.casino.holdem.Cards;
import dev.alphasucks.everflamecore.casino.holdem.HoldemGame;
import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

// Texas Hold'em is played against the other players, so only luck above the lowest at the table counts. For that
// luck a player may get a second pair of hole cards from the undealt deck and keep whichever pair is stronger.
public final class HoldemLuck
{
    private HoldemLuck() {}

    public static void afterDeal(HoldemGame game, int[] deck, int deckPos, Random random)
    {
        if (!LuckMath.ready() || !BLConfig.HOLDEM_ENABLED.get() || game.phase() != HoldemGame.Phase.PREFLOP)
            return;
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null)
            return;
        List<Integer> seats = new ArrayList<>();
        double[] luck = new double[HoldemGame.SEATS];
        double lowest = Double.MAX_VALUE;
        for (int i = 0; i < HoldemGame.SEATS; i++)
        {
            HoldemGame.Seat seat = game.seat(i);
            if (seat == null || !seat.inHand || seat.cards[0] == Cards.NONE || seat.cards[1] == Cards.NONE)
                continue;
            // A player who isn't online counts as luck 0.
            luck[i] = LuckMath.of(server.getPlayerList().getPlayer(seat.id));
            lowest = Math.min(lowest, luck[i]);
            seats.add(i);
        }
        if (seats.size() < 2)
            return;
        Collections.shuffle(seats, random);
        for (int i : seats)
        {
            double chance = LuckMath.positive(luck[i] - lowest, BLConfig.HOLDEM_CHANCE_PER_LUCK, BLConfig.HOLDEM_CHANCE_MAX);
            if (chance <= 0 || random.nextDouble() >= chance)
                continue;
            int left = deck.length - deckPos;
            if (left < 2)
                return;
            int a = deckPos + random.nextInt(left);
            int b = deckPos + random.nextInt(left - 1);
            if (b >= a)
                b++;
            int[] cards = game.seat(i).cards;
            double before = strength(cards[0], cards[1]);
            double after = strength(deck[a], deck[b]);
            if (after > before)
            {
                // Swap, so the old cards go back into the undealt deck where the new ones were.
                int oldA = cards[0], oldB = cards[1];
                cards[0] = deck[a];
                cards[1] = deck[b];
                deck[a] = oldA;
                deck[b] = oldB;
            }
            LuckMath.debug("hold'em second deal for {} (luck {} above the table): {} vs {}, kept {}", game.seat(i).name,
                luck[i] - lowest, before, after, after > before ? "the second" : "the first");
        }
    }

    // How good two hole cards are before the flop (the Chen formula, unrounded).
    static double strength(int a, int b)
    {
        int high = Math.max(Cards.value(a), Cards.value(b));
        int low = Math.min(Cards.value(a), Cards.value(b));
        double score = switch (high)
        {
            case 14 -> 10;
            case 13 -> 8;
            case 12 -> 7;
            case 11 -> 6;
            default -> high / 2.0;
        };
        if (high == low)
            return Math.max(5, score * 2);
        if (Cards.suit(a) == Cards.suit(b))
            score += 2;
        int gap = high - low - 1;
        score -= switch (gap)
        {
            case 0 -> 0;
            case 1 -> 1;
            case 2 -> 2;
            case 3 -> 4;
            default -> 5;
        };
        if (gap <= 1 && high < 12)
            score += 1;
        return score;
    }
}
