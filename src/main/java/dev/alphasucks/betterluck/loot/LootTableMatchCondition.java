package dev.alphasucks.betterluck.loot;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

public record LootTableMatchCondition(Pattern pattern, Map<ResourceLocation, Boolean> cache) implements LootItemCondition
{
    public LootTableMatchCondition(Pattern pattern)
    {
        // Each table id is matched once; conditions are rebuilt on every datapack reload, so the cache stays fresh.
        this(pattern, new ConcurrentHashMap<>());
    }

    private static final Codec<Pattern> PATTERN = Codec.STRING.comapFlatMap(s -> {
        try
        {
            return DataResult.success(Pattern.compile(s));
        }
        catch (RuntimeException e)
        {
            return DataResult.error(() -> "Bad loot_table_id pattern " + s + ": " + e.getMessage());
        }
    }, Pattern::pattern);

    public static final MapCodec<LootTableMatchCondition> CODEC =
        PATTERN.fieldOf("loot_table_id").xmap(LootTableMatchCondition::new, LootTableMatchCondition::pattern);
    public static final LootItemConditionType TYPE = new LootItemConditionType(CODEC);

    @Override
    public LootItemConditionType getType()
    {
        return TYPE;
    }

    @Override
    public boolean test(LootContext context)
    {
        ResourceLocation id = context.getQueriedLootTableId();
        if (id == null)
            return false;
        // This runs on every loot roll, so the cached answer is read without building a lambda.
        Boolean known = this.cache.get(id);
        return known != null ? known : this.cache.computeIfAbsent(id, k -> this.pattern.matcher(k.toString()).matches());
    }
}
