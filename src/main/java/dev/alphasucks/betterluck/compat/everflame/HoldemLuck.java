package dev.alphasucks.betterluck.compat.everflame;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import dev.alphasucks.everflamecore.casino.holdem.Cards;
import dev.alphasucks.everflamecore.casino.holdem.HandEval;
import dev.alphasucks.everflamecore.casino.holdem.HoldemGame;
import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

// Texas Hold'em is played against the other players, so only luck above the lowest among the players in the hand
// counts. That luck leans the deal: stronger starting pairs are more likely (the best pair lean times as likely as the
// worst), and a flop, turn or river card that would put the player ahead of everyone else is lean times as likely.
public final class HoldemLuck
{
    private HoldemLuck() {}

    // Each seat's lean, or null if nobody at the table has any.
    static double[] leans(HoldemGame game)
    {
        if (!LuckMath.ready() || !BLConfig.HOLDEM_ENABLED.get())
            return null;
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null)
            return null;
        double[] luck = new double[HoldemGame.SEATS];
        double lowest = Double.MAX_VALUE;
        int inHand = 0;
        for (int i = 0; i < HoldemGame.SEATS; i++)
        {
            if (!holding(game, i))
                continue;
            // A player who isn't online counts as luck 0.
            luck[i] = LuckMath.of(server.getPlayerList().getPlayer(game.seat(i).id));
            lowest = Math.min(lowest, luck[i]);
            inHand++;
        }
        if (inHand < 2)
            return null;
        double[] lean = new double[HoldemGame.SEATS];
        boolean any = false;
        for (int i = 0; i < HoldemGame.SEATS; i++)
        {
            lean[i] = holding(game, i) ? LuckMath.lean(luck[i] - lowest, BLConfig.HOLDEM_LEAN_PER_LUCK, BLConfig.HOLDEM_LEAN_MAX) : 1;
            any |= lean[i] > 1;
        }
        return any ? lean : null;
    }

    private static boolean holding(HoldemGame game, int i)
    {
        HoldemGame.Seat seat = game.seat(i);
        return seat != null && seat.live() && seat.cards[0] != Cards.NONE && seat.cards[1] != Cards.NONE;
    }

    // ------------------------------------------------------------ hole cards

    public static void afterDeal(HoldemGame game, int[] deck, int deckPos, Random random)
    {
        if (game.phase() != HoldemGame.Phase.PREFLOP)
            return;
        double[] lean = leans(game);
        if (lean == null)
            return;
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < HoldemGame.SEATS; i++)
            if (lean[i] > 1)
                order.add(i);
        Collections.shuffle(order, random);
        for (int i : order)
        {
            int[] hole = game.seat(i).cards;
            // The pool is this player's two cards plus every undealt card; the new pair comes from it.
            int undealt = deck.length - deckPos;
            int[] pool = new int[undealt + 2];
            pool[0] = hole[0];
            pool[1] = hole[1];
            System.arraycopy(deck, deckPos, pool, 2, undealt);
            int n = pool.length;
            double total = 0;
            double[] weight = new double[n * n];
            for (int a = 0; a < n; a++)
                for (int b = a + 1; b < n; b++)
                {
                    weight[a * n + b] = Math.pow(lean[i], percentile(pool[a], pool[b]));
                    total += weight[a * n + b];
                }
            double t = random.nextDouble() * total;
            int pa = 0, pb = 1;
            search:
            for (int a = 0; a < n; a++)
                for (int b = a + 1; b < n; b++)
                {
                    t -= weight[a * n + b];
                    if (t <= 0)
                    {
                        pa = a;
                        pb = b;
                        break search;
                    }
                }
            int[] before = hole.clone();
            // Cards picked from the deck swap places with the old hole cards that weren't picked.
            List<Integer> freed = new ArrayList<>();
            for (int k = 0; k < 2; k++)
                if (k != pa && k != pb)
                    freed.add(pool[k]);
            for (int p : new int[] {pa, pb})
                if (p >= 2)
                    deck[deckPos + p - 2] = freed.removeFirst();
            hole[0] = pool[pa];
            hole[1] = pool[pb];
            LuckMath.debug("hold'em lean {} for {}: {} -> {}", lean[i], game.seat(i).name, Arrays.toString(before), Arrays.toString(hole));
        }
    }

    // ------------------------------------------------------------ the board

    // Called before the game deals count board cards; deck[deckPos] is the burn card.
    public static void beforeBoard(HoldemGame game, int[] deck, int deckPos, int count)
    {
        double[] lean = leans(game);
        if (lean == null)
            return;
        Random random = new Random();
        boolean[] holding = new boolean[HoldemGame.SEATS];
        for (int i = 0; i < HoldemGame.SEATS; i++)
            holding[i] = holding(game, i);
        List<Integer> board = new ArrayList<>(game.board());
        for (int k = 0; k < count; k++)
        {
            int at = deckPos + 1 + k;
            if (at >= deck.length)
                return;
            double[] weight = new double[deck.length];
            long[] score = new long[HoldemGame.SEATS];
            double total = 0;
            for (int j = at; j < deck.length; j++)
            {
                board.add(deck[j]);
                // Score each hand once; a lucky player is ahead when nobody still in beats them.
                long best = Long.MIN_VALUE;
                for (int i = 0; i < HoldemGame.SEATS; i++)
                    if (holding[i])
                        best = Math.max(best, score[i] = strength(game.seat(i).cards, board));
                double w = 1;
                for (int i = 0; i < HoldemGame.SEATS; i++)
                    if (lean[i] > 1 && score[i] == best)
                        w *= lean[i];
                board.removeLast();
                weight[j] = w;
                total += w;
            }
            double t = random.nextDouble() * total;
            int pick = deck.length - 1;
            for (int j = at; j < deck.length; j++)
            {
                t -= weight[j];
                if (t <= 0)
                {
                    pick = j;
                    break;
                }
            }
            int card = deck[pick];
            deck[pick] = deck[at];
            deck[at] = card;
            board.add(card);
        }
        LuckMath.debug("hold'em board leaned {} -> {}", game.board(), board);
    }

    // Hand strength from two hole cards and the board so far. With five or more cards this is Everflame Core's own
    // showdown score; with fewer (part of the flop) it ranks trips, two pair, pair and high card the same way.
    static long strength(int[] hole, List<Integer> board)
    {
        int[] cards = new int[2 + board.size()];
        cards[0] = hole[0];
        cards[1] = hole[1];
        for (int k = 0; k < board.size(); k++)
            cards[2 + k] = board.get(k);
        if (cards.length >= 5)
            return HandEval.best(cards);
        int[] counts = new int[15];
        for (int c : cards)
            counts[Cards.value(c)]++;
        // Pack the category, then values by how many of each and how high, into one number.
        long packed;
        int trips = 0, pairs = 0;
        for (int v = 14; v >= 2; v--)
        {
            if (counts[v] >= 3)
                trips++;
            else if (counts[v] == 2)
                pairs++;
        }
        int category = trips > 0 ? 3 : pairs >= 2 ? 2 : pairs == 1 ? 1 : 0;
        packed = category;
        int digits = 0;
        for (int times = 4; times >= 1; times--)
            for (int v = 14; v >= 2; v--)
                if (counts[v] == times)
                {
                    packed = packed * 15 + v;
                    digits++;
                }
        // Always five value slots, so the category decides first.
        for (; digits < 5; digits++)
            packed *= 15;
        return packed;
    }

    // ------------------------------------------------------------ starting pairs

    private static final double[] PERCENTILE = new double[52 * 52];

    static
    {
        double[] chen = new double[52 * 52];
        double[] all = new double[52 * 51 / 2];
        int n = 0;
        for (int a = 0; a < 52; a++)
            for (int b = a + 1; b < 52; b++)
            {
                chen[a * 52 + b] = chen(a, b);
                all[n++] = chen[a * 52 + b];
            }
        Arrays.sort(all);
        for (int a = 0; a < 52; a++)
            for (int b = a + 1; b < 52; b++)
            {
                double c = chen[a * 52 + b];
                int lo = lower(all, c), hi = upper(all, c);
                PERCENTILE[a * 52 + b] = PERCENTILE[b * 52 + a] = (lo + hi) / 2.0 / all.length;
            }
    }

    // Where a starting pair ranks among all 1326, from 0 (the worst) to 1 (the best).
    static double percentile(int a, int b)
    {
        return PERCENTILE[a * 52 + b];
    }

    private static int lower(double[] sorted, double v)
    {
        int i = Arrays.binarySearch(sorted, v);
        if (i < 0)
            return -i - 1;
        while (i > 0 && sorted[i - 1] == v)
            i--;
        return i;
    }

    private static int upper(double[] sorted, double v)
    {
        int i = lower(sorted, v);
        while (i < sorted.length && sorted[i] == v)
            i++;
        return i;
    }

    // How good two hole cards are before the flop (the Chen formula, unrounded).
    static double chen(int a, int b)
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
