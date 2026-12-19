package dev.alphasucks.betterluck.loot;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

// Tracks a loot table being put into a container (a chest, barrel, pot, chest minecart or Lootr container), so the
// chests profile can match it whatever the table is called.
public final class ContainerFills
{
    private record Fill(ResourceLocation table, @Nullable Player player, Container container, @Nullable Vec3 origin, Level level,
                        long time, List<ItemStack> spill) {}
    private record User(Player player, Level level, long time) {}

    private static final ThreadLocal<Fill> CURRENT = new ThreadLocal<>();
    private static final ThreadLocal<User> USER = new ThreadLocal<>();

    private ContainerFills() {}

    public static void begin(LootTable table, Container container, LootParams params)
    {
        CURRENT.remove();
        ResourceLocation id = table.getLootTableId();
        if (id == null)
            return;
        ServerLevel level = params.getLevel();
        Player player = params.getParamOrNull(LootContextParams.THIS_ENTITY) instanceof Player p ? p : user(level);
        CURRENT.set(new Fill(id, player, container, params.getParamOrNull(LootContextParams.ORIGIN), level, level.getGameTime(),
            new ArrayList<>()));
    }

    // Extra items that didn't fit in the container (a pot has one slot) drop where the container is, instead of being
    // thrown away as the game does with loot that doesn't fit.
    public static void end()
    {
        Fill fill = CURRENT.get();
        CURRENT.remove();
        if (fill == null || fill.spill().isEmpty() || fill.origin() == null)
            return;
        Vec3 at = fill.origin();
        for (ItemStack stack : fill.spill())
            Containers.dropItemStack(fill.level(), at.x, at.y, at.z, stack);
    }

    // How many of the extra items fit in the container being filled, next to the normal loot. -1 when no container is
    // being filled with this table.
    public static int roomForExtras(Level level, @Nullable ResourceLocation tableId, int normalStacks)
    {
        Fill fill = current(level);
        if (fill == null || !fill.table().equals(tableId))
            return -1;
        int empty = 0;
        for (int i = 0; i < fill.container().getContainerSize(); i++)
            if (fill.container().getItem(i).isEmpty())
                empty++;
        return Math.max(0, empty - normalStacks);
    }

    public static void spill(Level level, List<ItemStack> stacks)
    {
        Fill fill = current(level);
        if (fill != null)
            fill.spill().addAll(stacks);
    }

    public static boolean isFilling(Level level, @Nullable ResourceLocation tableId)
    {
        Fill fill = current(level);
        return fill != null && fill.table().equals(tableId);
    }

    // The player whose container this is: the one who opened it, or, for a pot that holds its loot until it's
    // broken, the one breaking it.
    @Nullable
    public static Player player(Level level, @Nullable ResourceLocation tableId)
    {
        Fill fill = current(level);
        return fill != null && fill.table().equals(tableId) ? fill.player() : null;
    }

    @Nullable
    private static Fill current(Level level)
    {
        Fill fill = CURRENT.get();
        // The level and tick check means a fill another mod cut short can never leak into later rolls.
        if (fill == null || fill.level() != level || fill.time() != level.getGameTime())
            return null;
        return fill;
    }

    // The player breaking a pot or lighting a Brazier Chest.
    public static void beginUse(Player player)
    {
        USER.set(new User(player, player.level(), player.level().getGameTime()));
    }

    public static void endUse()
    {
        USER.remove();
    }

    @Nullable
    private static Player user(Level level)
    {
        User b = USER.get();
        return b != null && b.level() == level && b.time() == level.getGameTime() ? b.player() : null;
    }
}
