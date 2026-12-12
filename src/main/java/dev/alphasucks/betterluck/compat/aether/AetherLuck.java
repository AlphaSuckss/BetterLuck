package dev.alphasucks.betterluck.compat.aether;

import javax.annotation.Nullable;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.util.FakePlayer;

public final class AetherLuck
{
    private static final ThreadLocal<Use> SHEARER = new ThreadLocal<>();

    private record Use(Player player, long time) {}

    private AetherLuck() {}

    public static void startShearing(Player player)
    {
        SHEARER.set(new Use(player, player.level().getGameTime()));
    }

    public static void stopShearing()
    {
        SHEARER.remove();
    }

    @Nullable
    public static Player shearer()
    {
        Use use = SHEARER.get();
        if (use == null)
            return null;
        if (use.player().level().getGameTime() != use.time())
        {
            SHEARER.remove();
            return null;
        }
        return use.player();
    }

    @Nullable
    public static Player player(@Nullable Entity entity, ModConfigSpec.BooleanValue part)
    {
        if (!(entity instanceof Player player) || entity instanceof FakePlayer || player.level().isClientSide || !LuckMath.ready()
            || !BLConfig.AETHER_ENABLED.get() || !part.get())
            return null;
        return player;
    }

    public static boolean anotherTry(Player player, ModConfigSpec.DoubleValue perLuck, ModConfigSpec.DoubleValue max, String what)
    {
        double chance = LuckMath.positive(LuckMath.of(player), perLuck, max);
        if (chance <= 0 || player.getRandom().nextDouble() >= chance)
            return false;
        LuckMath.debug("{} for {}: another try", what, player.getScoreboardName());
        return true;
    }
}
