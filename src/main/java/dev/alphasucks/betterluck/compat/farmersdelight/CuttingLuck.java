package dev.alphasucks.betterluck.compat.farmersdelight;

import org.jetbrains.annotations.Nullable;

import net.minecraft.world.entity.player.Player;

public final class CuttingLuck
{
    private static final ThreadLocal<Player> USER = new ThreadLocal<>();

    private CuttingLuck() {}

    public static void begin(@Nullable Player player)
    {
        USER.set(player);
    }

    public static void end()
    {
        USER.remove();
    }

    @Nullable
    public static Player current()
    {
        return USER.get();
    }
}
