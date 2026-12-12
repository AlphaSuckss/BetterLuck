package dev.alphasucks.betterluck.loot;

import com.mojang.serialization.MapCodec;

import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

public record QuestRewardCondition() implements LootItemCondition
{
    public static final QuestRewardCondition INSTANCE = new QuestRewardCondition();
    public static final MapCodec<QuestRewardCondition> CODEC = MapCodec.unit(INSTANCE);
    public static final LootItemConditionType TYPE = new LootItemConditionType(CODEC);

    @Override
    public LootItemConditionType getType()
    {
        return TYPE;
    }

    @Override
    public boolean test(LootContext context)
    {
        return QuestRewards.current(context.getLevel()) != null;
    }
}
