package dev.alphasucks.betterluck.compat.minevegas;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

import javax.annotation.Nullable;

import dev.alphasucks.betterluck.BetterLuck;
import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class CasinoLuck
{
    public enum Game
    {
        ROULETTE(() -> BLConfig.CASINO_ROULETTE, null),
        SLOTS(() -> BLConfig.CASINO_SLOTS, "SLOTS"),
        WHEEL(() -> BLConfig.CASINO_WHEEL, "WHEEL"),
        PLINKO(() -> BLConfig.CASINO_PLINKO, "PLINKO"),
        DERBY(() -> BLConfig.CASINO_DERBY, null);

        final Supplier<ModConfigSpec.BooleanValue> toggle;
        @Nullable
        final String poolField;

        Game(Supplier<ModConfigSpec.BooleanValue> toggle, @Nullable String poolField)
        {
            this.toggle = toggle;
            this.poolField = poolField;
        }
    }

    public enum CardGame
    {
        BLACKJACK(() -> BLConfig.CASINO_BLACKJACK),
        BACCARAT(() -> BLConfig.CASINO_BACCARAT),
        POKER(() -> BLConfig.CASINO_POKER);

        final Supplier<ModConfigSpec.BooleanValue> toggle;

        CardGame(Supplier<ModConfigSpec.BooleanValue> toggle)
        {
            this.toggle = toggle;
        }
    }

    private static final String[] PACKAGES = {"fr.mehdi.roulette.", "fr.minevegas.casino."};

    private static final Map<Game, Double> NATURAL = new EnumMap<>(Game.class);

    private CasinoLuck() {}

    static boolean on(ModConfigSpec.BooleanValue game)
    {
        return LuckMath.ready() && BLConfig.CASINO_ENABLED.get() && game.get();
    }

    // How far a player's luck leans a game: good outcomes are this many times as likely as they would be otherwise.
    public static double lean(@Nullable ServerPlayer player)
    {
        return player == null ? 1 : LuckMath.lean(LuckMath.of(player), BLConfig.CASINO_LEAN_PER_LUCK, BLConfig.CASINO_LEAN_MAX);
    }

    // A win chance with the lean applied: each winning outcome counts lean times, so a chance p becomes
    // lean * p / (lean * p + 1 - p). 48.6% red at roulette becomes 65.4% at a lean of 2.
    public static double leanChance(double percent, double lean)
    {
        double p = percent / 100;
        return 100 * lean * p / (lean * p + 1 - p);
    }

    public static int adjustChance(Game game, int chance, @Nullable ServerPlayer player)
    {
        return adjustChance(game, chance, player, 1);
    }

    // MineVegas pays green at roulette on chance/18 rather than chance percent, so a green bet leans its own odds.
    public static int adjustRoulette(Object table, int chance, @Nullable ServerPlayer player)
    {
        return adjustChance(Game.ROULETTE, chance, player, player != null && stakedGreen(table) ? 18 : 1);
    }

    private static int adjustChance(Game game, int chance, @Nullable ServerPlayer player, int scale)
    {
        if (player == null || !on(game.toggle.get()))
            return chance;
        double lean = lean(player);
        if (lean == 1)
            return chance;
        double base;
        if (chance >= 0)
            base = chance;
        else if (BLConfig.CASINO_UNSET_ODDS.get())
        {
            Double natural = natural(game);
            if (natural == null)
                return chance;
            base = natural;
        }
        else
            return chance;
        double target = Mth.clamp(scale * leanChance(base / scale, lean), 0, 100);
        // MineVegas takes whole percents; round randomly so e.g. 65.4 averages out to 65.4 rather than 65.
        int whole = (int) Math.floor(target);
        if (whole < 100 && player.getRandom().nextDouble() < target - whole)
            whole++;
        LuckMath.debug("casino {} for {} (lean {}): chance {} -> {}", game, player.getScoreboardName(), lean, chance, whole);
        return whole;
    }

    private static volatile Method stakedColor;

    private static boolean stakedGreen(Object table)
    {
        try
        {
            Method colour = stakedColor;
            if (colour == null)
            {
                colour = Class.forName(table.getClass().getPackageName() + ".RouletteMenu", false, table.getClass().getClassLoader())
                    .getMethod("stakedColor", net.minecraft.world.Container.class);
                stakedColor = colour;
            }
            return TableLuck.field(table, "bets") instanceof net.minecraft.world.Container bets && (int) colour.invoke(null, bets) == 2;
        }
        catch (ReflectiveOperationException | RuntimeException e)
        {
            return false;
        }
    }

    private static volatile Method baccaratCheck;

    public static boolean isBaccarat(Object table)
    {
        try
        {
            Method check = baccaratCheck;
            if (check == null || check.getDeclaringClass() != table.getClass())
            {
                check = table.getClass().getDeclaredMethod("baccarat");
                check.setAccessible(true);
                baccaratCheck = check;
            }
            return (boolean) check.invoke(table);
        }
        catch (ReflectiveOperationException | RuntimeException e)
        {
            return false;
        }
    }

    @Nullable
    private static synchronized Double natural(Game game)
    {
        if (NATURAL.containsKey(game))
            return NATURAL.get(game);
        Double value = switch (game)
        {
            case ROULETTE -> 100.0 * 18 / 37;
            case DERBY -> 25.0;
            default -> fromPool(game.poolField);
        };
        NATURAL.put(game, value);
        return value;
    }

    private static Class<?> oddsClass() throws ClassNotFoundException
    {
        for (String pkg : PACKAGES)
        {
            try
            {
                return Class.forName(pkg + "CasinoOdds");
            }
            catch (ClassNotFoundException ignored)
            {
                // try the next MineVegas version
            }
        }
        throw new ClassNotFoundException("CasinoOdds");
    }

    @Nullable
    private static Double fromPool(String fieldName)
    {
        try
        {
            Class<?> odds = oddsClass();
            Field field = odds.getDeclaredField(fieldName);
            field.setAccessible(true);
            Object pool = field.get(null);
            Method wins = pool.getClass().getDeclaredMethod("wins");
            Method losses = pool.getClass().getDeclaredMethod("losses");
            wins.setAccessible(true);
            losses.setAccessible(true);
            int w = ((int[]) wins.invoke(pool)).length;
            int l = ((int[]) losses.invoke(pool)).length;
            return w + l == 0 ? null : 100.0 * w / (w + l);
        }
        catch (ReflectiveOperationException | RuntimeException e)
        {
            BetterLuck.LOGGER.warn("Better Luck could not read MineVegas's {} odds; luck will only apply where a win chance is set", fieldName, e);
            return null;
        }
    }
}
