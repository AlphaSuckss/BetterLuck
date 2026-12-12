package dev.alphasucks.betterluck.compat.overgeared;

import javax.annotation.Nullable;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.util.RandomSource;
import net.stirdrem.overgeared.ForgingQuality;

public final class OvergearedLuck
{
    private OvergearedLuck() {}

    public static boolean on()
    {
        return LuckMath.ready() && BLConfig.OG_ENABLED.get();
    }

    @Nullable
    public static ForgingQuality step(@Nullable ForgingQuality quality, double chance, RandomSource random)
    {
        if (quality == null || quality == ForgingQuality.NONE || chance == 0 || random.nextDouble() >= Math.abs(chance))
            return quality;
        if (chance > 0)
        {
            ForgingQuality top = BLConfig.OG_BUMP_TO_MASTER.get() ? ForgingQuality.MASTER : ForgingQuality.PERFECT;
            return quality.ordinal() < top.ordinal() ? ForgingQuality.values()[quality.ordinal() + 1] : quality;
        }
        return quality == ForgingQuality.POOR ? quality : ForgingQuality.values()[quality.ordinal() - 1];
    }
}
