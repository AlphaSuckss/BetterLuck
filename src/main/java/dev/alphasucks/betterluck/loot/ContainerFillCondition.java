package dev.alphasucks.betterluck.loot;

import com.mojang.serialization.MapCodec;

import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

public record ContainerFillCondition() implements LootItemCondition
{
    public static final ContainerFillCondition INSTANCE = new ContainerFillCondition();
    public static final MapCodec<ContainerFillCondition> CODEC = MapCodec.unit(INSTANCE);
    public static final LootItemConditionType TYPE = new LootItemConditionType(CODEC);

    @Override
    public LootItemConditionType getType()
    {
        return TYPE;
    }

    @Override
    public boolean test(LootContext context)
    {
        return BLConfig.CHESTS_ANY_CONTAINER.get() && ContainerFills.isFilling(context.getLevel(), context.getQueriedLootTableId());
    }
}
