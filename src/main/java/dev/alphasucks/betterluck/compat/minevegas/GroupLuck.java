package dev.alphasucks.betterluck.compat.minevegas;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.IntSupplier;
import java.util.function.IntToDoubleFunction;
import java.util.function.IntUnaryOperator;

import javax.annotation.Nullable;

import dev.alphasucks.betterluck.BetterLuck;
import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.neoforged.neoforge.common.ModConfigSpec;

// Luck in MineVegas group rounds. Each player gets the same bias they would have alone (cardBiasPerLuck/cardBiasMax),
// as a signed percent. A card or result is drawn twice with the strongest player's percent as the chance, and the one
// that scores better for the players is kept: a card for one hand scores for that player only, a shared card or
// result scores for everyone, weighted by their percent.
public final class GroupLuck
{
    // One group round: each seat's percent (negative for bad luck) and, for baccarat, the bet each seat backs.
    public record Seats(double[] favour, @Nullable int[] bets)
    {
        public double strongest()
        {
            double most = 0;
            for (double f : favour)
                most = Math.max(most, Math.abs(f));
            return most;
        }

        public double favour(int seat)
        {
            return seat >= 0 && seat < favour.length ? favour[seat] : 0;
        }
    }

    private static final Map<Object, Seats> ROUNDS = Collections.synchronizedMap(new WeakHashMap<>());

    private GroupLuck() {}

    public static boolean on(ModConfigSpec.BooleanValue game)
    {
        return LuckMath.ready() && BLConfig.CASINO_ENABLED.get() && BLConfig.CASINO_GROUP_ROUNDS.get() && game.get();
    }

    public static double favour(@Nullable ServerPlayer player)
    {
        if (player == null)
            return 0;
        return LuckMath.signed(LuckMath.of(player), BLConfig.CASINO_CARD_BIAS_PER_LUCK, BLConfig.CASINO_CARD_BIAS_MAX);
    }

    @Nullable
    public static Seats seats(Object round)
    {
        return ROUNDS.get(round);
    }

    // Draws a card for the given seats: with the strongest seat's percent as the chance, the shoe compares its top two
    // cards and deals the one that scores higher. score(player, card) is that seat's own view of the card.
    public static int drawFor(Seats seats, int[] who, ShoeDraw shoe, SeatScore score)
    {
        double percent = 0;
        for (int seat : who)
            percent = Math.max(percent, Math.abs(seats.favour(seat)));
        int chance = (int) Math.round(percent);
        if (chance <= 0)
            return shoe.draw();
        List<Integer> left = shoeCards(shoe.shoe());
        int top = left != null && !left.isEmpty() ? left.get(left.size() - 1) : -1;
        int card = shoe.drawFavouring(chance, c ->
        {
            double total = 0;
            for (int seat : who)
            {
                double f = seats.favour(seat);
                if (f != 0)
                    total += f * score.value(seat, c);
            }
            return total;
        });
        // MineVegas leaves the card it passed over on top of the shoe, so the next player would get it. Put it back
        // somewhere random instead, so one player's luck doesn't hand the next player the leftovers.
        if (left != null && card != top && !left.isEmpty() && left.get(left.size() - 1) == top)
            left.add(ThreadLocalRandom.current().nextInt(left.size()), left.remove(left.size() - 1));
        return card;
    }

    private static Field shoeCardsField;

    @SuppressWarnings("unchecked")
    @Nullable
    private static List<Integer> shoeCards(Object shoe)
    {
        try
        {
            if (shoeCardsField == null)
            {
                Field f = shoe.getClass().getDeclaredField("cards");
                f.setAccessible(true);
                shoeCardsField = f;
            }
            return (List<Integer>) shoeCardsField.get(shoe);
        }
        catch (ReflectiveOperationException | RuntimeException e)
        {
            return null;
        }
    }

    // A shared result (a roulette pocket, a race winner): maybe roll it again and keep the one more of the table's
    // luck backs. lanes[i] is what seat i bet on, laneOf maps a result to the lane it pays.
    public static int pickResult(int first, IntSupplier again, double[] favour, int[] lanes, IntUnaryOperator laneOf, RandomSource random,
                                 String what)
    {
        double strongest = 0;
        for (double f : favour)
            strongest = Math.max(strongest, Math.abs(f));
        if (strongest <= 0 || random.nextDouble() * 100 >= strongest)
            return first;
        int second = again.getAsInt();
        double a = 0, b = 0;
        for (int i = 0; i < favour.length; i++)
        {
            if (laneOf.applyAsInt(first) == lanes[i])
                a += favour[i];
            if (laneOf.applyAsInt(second) == lanes[i])
                b += favour[i];
        }
        int kept = b > a ? second : first;
        LuckMath.debug("casino group {}: rolled {} and {}, kept {}", what, first, second, kept);
        return kept;
    }

    public interface ShoeDraw
    {
        Object shoe();

        int draw();

        int drawFavouring(int percent, IntToDoubleFunction score);
    }

    public interface SeatScore
    {
        double value(int seat, int card);
    }

    // ------------------------------------------------------------ round start (card tables)

    private static Method countMethod, seatMethod, ownerMethod, choiceMethod;
    private static boolean broken;

    // Called when a blackjack, baccarat or poker table starts a group round: records each seat's percent for the round.
    public static void startCardRound(Object table, ServerLevel server, CasinoLuck.CardGame game)
    {
        if (!on(game.toggle.get()) || broken)
            return;
        try
        {
            // Once per round, so no need to cache these two.
            Field roundField = table.getClass().getDeclaredField("round");
            Field groupField = table.getClass().getDeclaredField("group");
            roundField.setAccessible(true);
            groupField.setAccessible(true);
            Object round = roundField.get(table);
            Object lobby = groupField.get(table);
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
            double[] favour = new double[count];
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
                UUID owner = (UUID) ownerMethod.invoke(seat);
                favour[i] = favour(server.getServer().getPlayerList().getPlayer(owner));
                any |= favour[i] != 0;
                if (bets != null)
                    bets[i] = (int) choiceMethod.invoke(seat);
            }
            if (!any)
                return;
            ROUNDS.put(round, new Seats(favour, bets));
            LuckMath.debug("casino group {} with {} players: bias {}", game, count, Arrays.toString(favour));
        }
        catch (ReflectiveOperationException | RuntimeException e)
        {
            broken = true;
            BetterLuck.LOGGER.warn("Better Luck could not read a MineVegas group round; group rounds get no luck", e);
        }
    }

    // ------------------------------------------------------------ helpers for the round mixins

    private static Field seatCards, seatDoubled;

    @SuppressWarnings("unchecked")
    public static List<Integer> cards(Object seat)
    {
        try
        {
            if (seatCards == null || seatCards.getDeclaringClass() != seat.getClass())
            {
                Field f = seat.getClass().getDeclaredField("cards");
                f.setAccessible(true);
                seatCards = f;
            }
            return (List<Integer>) seatCards.get(seat);
        }
        catch (ReflectiveOperationException e)
        {
            throw new IllegalStateException(e);
        }
    }

    public static boolean doubled(Object seat)
    {
        try
        {
            if (seatDoubled == null || seatDoubled.getDeclaringClass() != seat.getClass())
            {
                Field f = seat.getClass().getDeclaredField("doubled");
                f.setAccessible(true);
                seatDoubled = f;
            }
            return seatDoubled.getBoolean(seat);
        }
        catch (ReflectiveOperationException e)
        {
            return false;
        }
    }

    // The seat getting the next card in a "deal one to everyone else" loop: the first seat after seat 0 that is a card
    // behind it.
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

    private static final Map<String, Method> ACCESSORS = new java.util.concurrent.ConcurrentHashMap<>();

    // Reads a component of one of MineVegas's private records (a group entry's member, a race participant's lane).
    @Nullable
    public static Object component(Object record, String name)
    {
        try
        {
            Method m = ACCESSORS.get(record.getClass().getName() + "#" + name);
            if (m == null)
            {
                m = record.getClass().getDeclaredMethod(name);
                m.setAccessible(true);
                ACCESSORS.put(record.getClass().getName() + "#" + name, m);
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

    @SuppressWarnings("unchecked")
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
