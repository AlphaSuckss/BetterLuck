package dev.alphasucks.betterluck.loot;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

// Loot a mod rolls for a player without saying who it's for: a loot box they open, a balloon they pop, a barter they
// paid for. Some of those only use the first item of the roll, so their extra items are kept apart and given separately.
public final class HandedLoot
{
    private record Roll(@Nullable Player player, boolean box, boolean apart, Level level, long time, List<ItemStack> extras) {}

    private static final ThreadLocal<Roll> CURRENT = new ThreadLocal<>();

    private HandedLoot() {}

    public static void beginBox(@Nullable Player player, Level level, boolean apart)
    {
        CURRENT.set(new Roll(player, true, apart, level, level.getGameTime(), new ArrayList<>()));
    }

    public static void beginBarter(Level level)
    {
        CURRENT.set(new Roll(null, false, true, level, level.getGameTime(), new ArrayList<>()));
    }

    // Returns the extra items that were kept apart.
    public static List<ItemStack> end()
    {
        Roll roll = CURRENT.get();
        CURRENT.remove();
        return roll == null ? List.of() : roll.extras();
    }

    public static boolean isBox(Level level)
    {
        Roll roll = current(level);
        return roll != null && roll.box();
    }

    @Nullable
    public static Player player(Level level)
    {
        Roll roll = current(level);
        return roll == null ? null : roll.player();
    }

    public static boolean keepApart(Level level, List<ItemStack> extras)
    {
        Roll roll = current(level);
        if (roll == null || !roll.apart())
            return false;
        roll.extras().addAll(extras);
        return true;
    }

    @Nullable
    private static Roll current(Level level)
    {
        Roll roll = CURRENT.get();
        // The level and tick check means a roll another mod cut short can never leak into later ones.
        return roll != null && roll.level() == level && roll.time() == level.getGameTime() ? roll : null;
    }
}
