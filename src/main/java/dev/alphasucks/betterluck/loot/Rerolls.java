package dev.alphasucks.betterluck.loot;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet;

public final class Rerolls
{
    private static final ThreadLocal<Integer> DEPTH = ThreadLocal.withInitial(() -> 0);

    private Rerolls() {}

    public static boolean active()
    {
        return DEPTH.get() > 0;
    }

    @Nullable
    public static LootParams paramsFor(LootTable table, LootContext context)
    {
        LootContextParamSet set = table.getParamSet();
        boolean complete = true;
        for (LootContextParam<?> param : set.getRequired())
            if (!context.hasParam(param))
                complete = false;
        if (!complete)
        {
            LootContextParamSet.Builder present = LootContextParamSet.builder();
            for (LootContextParam<?> param : set.getAllowed())
                if (context.hasParam(param))
                    present.optional(param);
            set = present.build();
        }
        LootParams.Builder builder = new LootParams.Builder((ServerLevel) context.getLevel()).withLuck(context.getLuck());
        for (LootContextParam<?> param : set.getAllowed())
            copy(context, builder, param);
        try
        {
            return builder.create(set);
        }
        catch (IllegalArgumentException e)
        {
            return null;
        }
    }

    private static <T> void copy(LootContext context, LootParams.Builder builder, LootContextParam<T> param)
    {
        T value = context.getParamOrNull(param);
        if (value != null)
            builder.withParameter(param, value);
    }

    public static List<ItemStack> roll(LootTable table, LootParams params, LootContext context)
    {
        DEPTH.set(DEPTH.get() + 1);
        try
        {
            return table.getRandomItems(params, context.getRandom());
        }
        finally
        {
            DEPTH.set(DEPTH.get() - 1);
        }
    }
}
