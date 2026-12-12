package dev.alphasucks.betterluck.loot;

import javax.annotation.Nullable;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootTable;

public final class QuestRewards
{
    public record Quest(ResourceLocation id, @Nullable LootTable table, Level level, long time) {}

    private static final ThreadLocal<Quest> CURRENT = new ThreadLocal<>();

    private QuestRewards() {}

    public static void begin(Level level, @Nullable ResourceLocation id)
    {
        CURRENT.remove();
        if (id != null)
            CURRENT.set(new Quest(id, null, level, level.getGameTime()));
    }

    public static void table(@Nullable LootTable table)
    {
        Quest quest = CURRENT.get();
        if (quest != null && table != null)
            CURRENT.set(new Quest(quest.id(), table, quest.level(), quest.time()));
    }

    public static void end()
    {
        CURRENT.remove();
    }

    @Nullable
    public static Quest current(Level level)
    {
        Quest quest = CURRENT.get();
        // The level and tick check means a roll another mod cut short can never leak into later rolls.
        if (quest == null || quest.level() != level || quest.time() != level.getGameTime())
            return null;
        return quest;
    }
}
