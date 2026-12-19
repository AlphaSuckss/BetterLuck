package dev.alphasucks.betterluck.compat.minevegas;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.IntUnaryOperator;

import javax.annotation.Nullable;

import dev.alphasucks.betterluck.BetterLuck;
import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;

// Luck at MineVegas's card tables and in its group games. Each player has a lean (CasinoLuck.lean): before a card is
// dealt, the card on top of the shoe is picked so that cards which help that player more than an average card would
// are lean times as likely. A card for one hand leans by that player's luck, a shared card by everyone's. MineVegas
// then deals it as usual, its own bias setting included.
public final class TableLuck
{
    // One round: each seat's lean and, for baccarat, the bet each seat backs (Bet ordinal).
    public record Seats(double[] lean, @Nullable int[] bets)
    {
        public double lean(int seat)
        {
            return seat >= 0 && seat < lean.length ? lean[seat] : 1;
        }
    }

    private static final Map<Object, Seats> ROUNDS = Collections.synchronizedMap(new WeakHashMap<>());

    private TableLuck() {}

    public static boolean groupOn(net.neoforged.neoforge.common.ModConfigSpec.BooleanValue game)
    {
        return LuckMath.ready() && CasinoLuck.on(game) && BLConfig.CASINO_GROUP_ROUNDS.get();
    }

    @Nullable
    public static Seats seats(Object round)
    {
        return ROUNDS.get(round);
    }

    // ------------------------------------------------------------ round start

    // A solo round: the player who started it.
    public static void startSolo(Object table, ServerPlayer player, CasinoLuck.CardGame game)
    {
        if (!LuckMath.ready() || !CasinoLuck.on(game.toggle.get()))
            return;
        double lean = CasinoLuck.lean(player);
        if (lean == 1)
            return;
        Object round = field(table, "round");
        if (round == null)
            return;
        int[] bets = null;
        if (game == CasinoLuck.CardGame.BACCARAT)
        {
            if (!(field(round, "baccaratBet") instanceof Enum<?> bet))
                return;
            bets = new int[] {bet.ordinal()};
        }
        ROUNDS.put(round, new Seats(new double[] {lean}, bets));
        LuckMath.debug("casino {} for {}: lean {}", game, player.getScoreboardName(), lean);
    }

    private static Method countMethod, seatMethod, ownerMethod, choiceMethod;
    private static boolean broken;

    // A group round: every seat at the table.
    public static void startGroup(Object table, ServerLevel server, CasinoLuck.CardGame game)
    {
        if (!groupOn(game.toggle.get()) || broken)
            return;
        try
        {
            Object round = field(table, "round");
            Object lobby = field(table, "group");
            if (round == null || lobby == null)
                return;
            if (countMethod == null)
            {
                countMethod = lobby.getClass().getDeclaredMethod("count");
                seatMethod = lobby.getClass().getDeclaredMethod("seat", int.class);
                countMethod.setAccessible(true);
                seatMethod.setAccessible(true);
            }
            int count = (int) countMethod.invoke(lobby);
            double[] lean = new double[count];
            int[] bets = game == CasinoLuck.CardGame.BACCARAT ? new int[count] : null;
            boolean any = false;
            for (int i = 0; i < count; i++)
            {
                Object seat = seatMethod.invoke(lobby, i);
                if (ownerMethod == null)
                {
                    ownerMethod = seat.getClass().getDeclaredMethod("owner");
                    choiceMethod = seat.getClass().getDeclaredMethod("choice");
                    ownerMethod.setAccessible(true);
                    choiceMethod.setAccessible(true);
                }
                // Offline players count as luck 0.
                lean[i] = CasinoLuck.lean(server.getServer().getPlayerList().getPlayer((UUID) ownerMethod.invoke(seat)));
                any |= lean[i] != 1;
                if (bets != null)
                    bets[i] = (int) choiceMethod.invoke(seat);
            }
            if (!any)
                return;
            ROUNDS.put(round, new Seats(lean, bets));
            LuckMath.debug("casino group {} with {} players: lean {}", game, count, Arrays.toString(lean));
        }
        catch (ReflectiveOperationException e)
        {
            broken = true;
            BetterLuck.LOGGER.warn("Better Luck could not read a MineVegas group round; group rounds get no luck", e);
        }
        catch (RuntimeException e)
        {
            // Only this round goes without luck.
            BetterLuck.LOGGER.debug("Better Luck skipped luck for a MineVegas group round", e);
        }
    }

    // ------------------------------------------------------------ the lean

    public interface SeatScore
    {
        // How good this card would be for the seat (MineVegas's own scoring: higher is better for the player).
        double value(int seat, int card);
    }

    // Puts the next card on top of the shoe. who are the seats the card matters to.
    public static void leanNext(Seats seats, Object shoe, int[] who, SeatScore score)
    {
        List<Integer> cards = shoeCards(shoe);
        if (cards == null || cards.size() < 2 || !riggedEmpty(shoe))
            return;
        int[] count = new int[52];
        for (int c : cards)
            if (c >= 0 && c < 52)
                count[c]++;
        double[] weight = new double[52];
        for (int c = 0; c < 52; c++)
            weight[c] = count[c];
        boolean leaned = false;
        for (int seat : who)
        {
            double lean = seats.lean(seat);
            if (lean == 1)
                continue;
            double[] value = new double[52];
            double sum = 0;
            for (int c = 0; c < 52; c++)
                if (count[c] > 0)
                {
                    value[c] = score.value(seat, c);
                    sum += value[c] * count[c];
                }
            double average = sum / cards.size();
            // A card that helps more than an average card from this shoe is lean times as likely.
            for (int c = 0; c < 52; c++)
                if (count[c] > 0 && value[c] > average + 1e-9)
                {
                    weight[c] *= lean;
                    leaned = true;
                }
        }
        if (!leaned)
            return;
        double total = 0;
        for (double w : weight)
            total += w;
        ThreadLocalRandom random = ThreadLocalRandom.current();
        double t = random.nextDouble() * total;
        int pick = -1;
        for (int c = 0; c < 52 && pick < 0; c++)
        {
            t -= weight[c];
            if (t <= 0 && count[c] > 0)
                pick = c;
        }
        if (pick < 0)
            return;
        // Take one copy of that card from a random place in the shoe and put it on top.
        int nth = random.nextInt(count[pick]);
        for (int i = 0; i < cards.size(); i++)
            if (cards.get(i) == pick && nth-- == 0)
            {
                cards.add(cards.remove(i));
                break;
            }
    }

    // A shared result (a roulette pocket, a race winner): each outcome is weighted by the lean of every player it pays.
    public static int pickShared(int rolled, int outcomes, double[] lean, int[] lanes, IntUnaryOperator laneOf, RandomSource random, String what)
    {
        boolean any = false;
        for (double l : lean)
            any |= l != 1;
        if (!any)
            return rolled;
        double[] weight = new double[outcomes];
        double total = 0;
        for (int o = 0; o < outcomes; o++)
        {
            double w = 1;
            for (int p = 0; p < lean.length; p++)
                if (laneOf.applyAsInt(o) == lanes[p])
                    w *= lean[p];
            weight[o] = w;
            total += w;
        }
        double t = random.nextDouble() * total;
        int pick = outcomes - 1;
        for (int o = 0; o < outcomes; o++)
        {
            t -= weight[o];
            if (t <= 0)
            {
                pick = o;
                break;
            }
        }
        LuckMath.debug("casino group {}: lean {}, result {}", what, Arrays.toString(lean), pick);
        return pick;
    }

    // ------------------------------------------------------------ reflection helpers

    private static final Map<String, Field> FIELDS = new ConcurrentHashMap<>();

    @Nullable
    static Object field(Object owner, String name)
    {
        try
        {
            String key = owner.getClass().getName() + "#" + name;
            Field f = FIELDS.get(key);
            if (f == null)
            {
                f = owner.getClass().getDeclaredField(name);
                f.setAccessible(true);
                FIELDS.put(key, f);
            }
            return f.get(owner);
        }
        catch (ReflectiveOperationException | RuntimeException e)
        {
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    @Nullable
    private static List<Integer> shoeCards(Object shoe)
    {
        return field(shoe, "cards") instanceof List<?> list ? (List<Integer>) list : null;
    }

    private static boolean riggedEmpty(Object shoe)
    {
        return !(field(shoe, "rigged") instanceof List<?> list) || list.isEmpty();
    }

    @SuppressWarnings("unchecked")
    public static List<Integer> cards(Object seat)
    {
        return (List<Integer>) field(seat, "cards");
    }

    public static boolean doubled(Object seat)
    {
        return field(seat, "doubled") instanceof Boolean b && b;
    }

    // The seat getting the next card in a "one card to everyone else" loop: the first seat after seat 0 a card behind it.
    public static int nextBehind(List<?> seats)
    {
        int lead = cards(seats.get(0)).size();
        for (int i = 1; i < seats.size(); i++)
            if (cards(seats.get(i)).size() < lead)
                return i;
        return -1;
    }

    public static int[] all(int count)
    {
        int[] all = new int[count];
        for (int i = 0; i < count; i++)
            all[i] = i;
        return all;
    }

    private static final Map<String, Method> ACCESSORS = new ConcurrentHashMap<>();

    // Reads a component of one of MineVegas's private records (a group entry's member, a race participant's lane).
    @Nullable
    public static Object component(Object record, String name)
    {
        try
        {
            String key = record.getClass().getName() + "#" + name;
            Method m = ACCESSORS.get(key);
            if (m == null)
            {
                m = record.getClass().getDeclaredMethod(name);
                m.setAccessible(true);
                ACCESSORS.put(key, m);
            }
            return m.invoke(record);
        }
        catch (ReflectiveOperationException | RuntimeException e)
        {
            return null;
        }
    }

    private static Method baccaratFavour, baccaratTotal;
    private static Object[] baccaratBets;

    public static double baccarat(int bet, List<Integer> player, List<Integer> banker, boolean toBanker, int card)
    {
        try
        {
            if (baccaratFavour == null)
            {
                Class<?> rules = Class.forName("fr.minevegas.casino.BaccaratRules");
                Class<?> bets = Class.forName("fr.minevegas.casino.BaccaratRules$Bet");
                baccaratBets = bets.getEnumConstants();
                baccaratTotal = rules.getDeclaredMethod("total", List.class);
                baccaratTotal.setAccessible(true);
                Method favour = rules.getDeclaredMethod("favour", bets, int.class, int.class, boolean.class, int.class);
                favour.setAccessible(true);
                baccaratFavour = favour;
            }
            if (bet < 0 || bet >= baccaratBets.length)
                return 0;
            int p = (int) baccaratTotal.invoke(null, player);
            int b = (int) baccaratTotal.invoke(null, banker);
            return (double) baccaratFavour.invoke(null, baccaratBets[bet], p, b, toBanker, card);
        }
        catch (ReflectiveOperationException | RuntimeException e)
        {
            return 0;
        }
    }
}
