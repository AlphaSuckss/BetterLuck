package dev.alphasucks.betterluck.loot;

import java.util.Iterator;
import java.util.UUID;

import javax.annotation.Nullable;

import dev.alphasucks.betterluck.mixin.TrialSpawnerDataAccessor;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawner;
import net.minecraft.world.level.storage.loot.LootTable;

public final class SpawnerRewards
{
    private record Reward(Player player, ResourceKey<LootTable> table, Level level, long time) {}

    private static final ThreadLocal<Reward> CURRENT = new ThreadLocal<>();

    private SpawnerRewards() {}

    public static void begin(ServerLevel level, TrialSpawner spawner, ResourceKey<LootTable> table)
    {
        CURRENT.remove();
        Iterator<UUID> players = ((TrialSpawnerDataAccessor) spawner.getData()).betterluck$detectedPlayers().iterator();
        if (!players.hasNext())
            return;
        Player player = level.getPlayerByUUID(players.next());
        if (player != null)
            CURRENT.set(new Reward(player, table, level, level.getGameTime()));
    }

    public static void end()
    {
        CURRENT.remove();
    }

    public static boolean isRewardTable(Level level, ResourceLocation tableId)
    {
        Reward reward = CURRENT.get();
        return current(level) != null && reward.table().location().equals(tableId);
    }

    @Nullable
    public static Player current(Level level)
    {
        Reward reward = CURRENT.get();
        // The level and tick check means a reward roll another mod cut short can never leak into later rolls.
        if (reward == null || reward.level() != level || reward.time() != level.getGameTime())
            return null;
        return reward.player();
    }
}
