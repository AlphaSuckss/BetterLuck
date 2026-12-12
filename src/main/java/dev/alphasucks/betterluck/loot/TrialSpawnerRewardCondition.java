package dev.alphasucks.betterluck.loot;

import com.mojang.serialization.MapCodec;

import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

public record TrialSpawnerRewardCondition() implements LootItemCondition
{
    public static final TrialSpawnerRewardCondition INSTANCE = new TrialSpawnerRewardCondition();
    public static final MapCodec<TrialSpawnerRewardCondition> CODEC = MapCodec.unit(INSTANCE);
    public static final LootItemConditionType TYPE = new LootItemConditionType(CODEC);

    @Override
    public LootItemConditionType getType()
    {
        return TYPE;
    }

    @Override
    public boolean test(LootContext context)
    {
        return SpawnerRewards.isRewardTable(context.getLevel(), context.getQueriedLootTableId());
    }
}
