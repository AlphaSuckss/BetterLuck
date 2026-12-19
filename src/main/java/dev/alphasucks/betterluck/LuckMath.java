package dev.alphasucks.betterluck;

import java.util.function.BooleanSupplier;

import javax.annotation.Nullable;

import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class LuckMath
{
    private LuckMath() {}

    public static boolean ready()
    {
        return BLConfig.SPEC.isLoaded();
    }

    public static double of(@Nullable Player player)
    {
        if (player == null || !ready())
            return 0;
        double max = BLConfig.MAX_COUNTED_LUCK.get();
        return Mth.clamp(player.getLuck(), -max, max);
    }

    public static double positive(double luck, ModConfigSpec.DoubleValue perLuck, ModConfigSpec.DoubleValue max)
    {
        if (luck <= 0)
            return 0;
        return Math.min(max.get(), luck * perLuck.get());
    }

    public static double signed(double luck, ModConfigSpec.DoubleValue perLuck, ModConfigSpec.DoubleValue max)
    {
        if (luck > 0)
            return Math.min(max.get(), luck * perLuck.get());
        if (luck < 0 && BLConfig.NEGATIVE_LUCK_PENALTIES.get())
            return -Math.min(max.get(), -luck * perLuck.get());
        return 0;
    }

    // A multiplier for how much more likely good outcomes are: 1 + luck * perLuck, up to max. Bad luck gives the inverse,
    // so at the same distance below zero good outcomes are that many times less likely.
    public static double lean(double luck, ModConfigSpec.DoubleValue perLuck, ModConfigSpec.DoubleValue max)
    {
        double most = Math.max(0, max.get() - 1);
        if (luck > 0)
            return 1 + Math.min(most, luck * perLuck.get());
        if (luck < 0 && BLConfig.NEGATIVE_LUCK_PENALTIES.get())
            return 1 / (1 + Math.min(most, -luck * perLuck.get()));
        return 1;
    }

    public static boolean luckyHit(boolean hit, @Nullable Player player, ModConfigSpec.DoubleValue perLuck, ModConfigSpec.DoubleValue max,
        net.minecraft.util.RandomSource random, String what)
    {
        return luckyZero(hit ? 0 : 1, player, perLuck, max, random, what) == 0;
    }

    public static int luckyZero(int roll, @Nullable Player player, ModConfigSpec.DoubleValue perLuck, ModConfigSpec.DoubleValue max,
        net.minecraft.util.RandomSource random, String what)
    {
        if (player == null || !ready())
            return roll;
        double chance = signed(of(player), perLuck, max);
        if (chance > 0 && roll != 0 && random.nextDouble() < chance)
        {
            debug("{} for {}: a miss turned into a hit", what, player.getScoreboardName());
            return 0;
        }
        if (chance < 0 && roll == 0 && random.nextDouble() < -chance)
        {
            debug("{} for {}: bad luck turned a hit into a miss", what, player.getScoreboardName());
            return 1;
        }
        return roll;
    }

    // For a roll that wins when it comes in under its odds: good luck lowers it, bad luck raises it, so the odds themselves
    // go up or down by luck * perLuck. Only for odds under 100%.
    public static double luckyRoll(double roll, @Nullable Player player, ModConfigSpec.DoubleValue perLuck, ModConfigSpec.DoubleValue max, String what)
    {
        double odds = oddsFactor(player, perLuck, max);
        if (odds != 1)
            debug("{} for {}: odds x{}", what, player.getScoreboardName(), odds);
        return roll / odds;
    }

    public static double oddsFactor(@Nullable Player player, ModConfigSpec.DoubleValue perLuck, ModConfigSpec.DoubleValue max)
    {
        if (player == null || !ready())
            return 1;
        double boost = signed(of(player), perLuck, max);
        return boost >= 0 ? 1 + boost : 1 / (1 - boost);
    }

    // Good luck may give a lost roll another try; bad luck may make a won one prove itself again.
    public static boolean anotherTry(boolean won, BooleanSupplier roll, @Nullable Player player, ModConfigSpec.DoubleValue perLuck,
        ModConfigSpec.DoubleValue max, net.minecraft.util.RandomSource random, String what)
    {
        if (player == null || !ready())
            return won;
        double chance = signed(of(player), perLuck, max);
        if (chance == 0 || won == chance > 0 || random.nextDouble() >= Math.abs(chance))
            return won;
        boolean again = roll.getAsBoolean();
        if (again != won)
            debug("{} for {}: {} on another try", what, player.getScoreboardName(), again ? "won" : "lost");
        return again;
    }

    @Nullable
    public static Player playerFrom(LootContext context)
    {
        if (context.getParamOrNull(LootContextParams.LAST_DAMAGE_PLAYER) instanceof Player p)
            return p;
        Entity self = context.getParamOrNull(LootContextParams.THIS_ENTITY);
        if (self instanceof Player p)
            return p;
        // Fishing hooks (vanilla's, and modded ones like Tide's that are plain projectiles) belong to the angler.
        if (self instanceof Projectile projectile && projectile.getOwner() instanceof Player p)
            return p;
        if (context.getParamOrNull(LootContextParams.ATTACKING_ENTITY) instanceof Player p)
            return p;
        return null;
    }

    public static double lootLuck(LootContext context, boolean fishing)
    {
        Player player = playerFrom(context);
        double playerLuck = of(player);
        if (fishing && !BLConfig.LOOT_FISHING_COUNTS_LUCK_OF_THE_SEA.get())
            return playerLuck;
        double max = BLConfig.MAX_COUNTED_LUCK.get();
        double contextLuck = Mth.clamp(context.getLuck(), -max, max);
        return player == null ? contextLuck : Math.max(contextLuck, playerLuck);
    }

    public static void debug(String message, Object... args)
    {
        if (debugOn())
            BetterLuck.LOGGER.info("[luck] " + message, args);
    }

    public static boolean debugOn()
    {
        return ready() && BLConfig.DEBUG_LOG.get();
    }
}
