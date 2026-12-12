package dev.alphasucks.betterluck.compat.tensura;

import javax.annotation.Nullable;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class TensuraLuck
{
    private TensuraLuck() {}

    @Nullable
    public static Player player(@Nullable Entity entity, ModConfigSpec.BooleanValue part)
    {
        if (!(entity instanceof Player player) || player.level().isClientSide || !LuckMath.ready()
            || !BLConfig.TENSURA_ENABLED.get() || !part.get())
            return null;
        return player;
    }

    public static double value(Player player, ModConfigSpec.DoubleValue perLuck, ModConfigSpec.DoubleValue max)
    {
        return LuckMath.signed(LuckMath.of(player), perLuck, max);
    }

    public static double addPoints(double chance, @Nullable Entity entity, ModConfigSpec.BooleanValue part,
        ModConfigSpec.DoubleValue perLuck, ModConfigSpec.DoubleValue max, double scale, String what)
    {
        Player player = player(entity, part);
        if (player == null)
            return chance;
        double points = value(player, perLuck, max);
        if (points == 0)
            return chance;
        double changed = Math.clamp(chance + points * scale, 0, 100 * scale);
        LuckMath.debug("Tensura {} for {}: {} -> {}", what, player.getScoreboardName(), chance, changed);
        return changed;
    }
}
