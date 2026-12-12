package dev.alphasucks.betterluck.compat.exdeorum;

import javax.annotation.Nullable;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.util.FakePlayer;

public final class ExDeorumLuck
{
    private static final ThreadLocal<Use> SIFTER = new ThreadLocal<>();

    private record Use(Player player, long time) {}

    private ExDeorumLuck() {}

    public static void startSifting(Player player)
    {
        SIFTER.set(new Use(player, player.level().getGameTime()));
    }

    public static void stopSifting()
    {
        SIFTER.remove();
    }

    @Nullable
    public static Player sifter()
    {
        Use use = SIFTER.get();
        if (use == null)
            return null;
        if (use.player().level().getGameTime() != use.time())
        {
            SIFTER.remove();
            return null;
        }
        return use.player();
    }

    @Nullable
    public static Player player(@Nullable Entity entity, ModConfigSpec.BooleanValue part)
    {
        if (!(entity instanceof Player player) || entity instanceof FakePlayer || player.level().isClientSide || !LuckMath.ready()
            || !BLConfig.EXD_ENABLED.get() || !part.get())
            return null;
        return player;
    }
}
