package dev.alphasucks.betterluck.compat.farmersdelight;

import javax.annotation.Nullable;

import net.minecraft.world.entity.player.Player;

public final class CuttingLuck
{
    private record Cutter(Player player, long time) {}

    private static final ThreadLocal<Cutter> USER = new ThreadLocal<>();

    private CuttingLuck() {}

    public static void begin(@Nullable Player player)
    {
        if (player == null)
            USER.remove();
        else
            USER.set(new Cutter(player, player.level().getGameTime()));
    }

    public static void end()
    {
        USER.remove();
    }

    @Nullable
    public static Player current()
    {
        Cutter cutter = USER.get();
        if (cutter == null)
            return null;
        if (cutter.player().level().getGameTime() != cutter.time())
        {
            USER.remove();
            return null;
        }
        return cutter.player();
    }
}
