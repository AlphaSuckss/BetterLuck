package dev.alphasucks.betterluck.compat.arkane;

import javax.annotation.Nullable;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.ModConfigSpec;

// Arkane Domains rolls its boss and jar drops without knowing whose they are, so the player is kept here meanwhile.
public final class ArkaneLuck
{
    private record Looter(Player player, long time) {}

    private static final ThreadLocal<Looter> CURRENT = new ThreadLocal<>();

    private ArkaneLuck() {}

    public static void begin(@Nullable Player player, ModConfigSpec.BooleanValue part)
    {
        CURRENT.remove();
        if (player != null && !player.level().isClientSide() && LuckMath.ready() && BLConfig.ARKANE_ENABLED.get() && part.get())
            CURRENT.set(new Looter(player, player.level().getGameTime()));
    }

    public static void end()
    {
        CURRENT.remove();
    }

    public static double roll(double roll)
    {
        Looter looter = CURRENT.get();
        if (looter == null || looter.time() != looter.player().level().getGameTime())
            return roll;
        return LuckMath.luckyRoll(roll, looter.player(), BLConfig.ARKANE_DROP_PER_LUCK, BLConfig.ARKANE_DROP_MAX, "Arkane Domains drop");
    }
}
