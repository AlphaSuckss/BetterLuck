package dev.alphasucks.betterluck.loot;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.Holder;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public final class EnchantUpgrade
{
    private EnchantUpgrade() {}

    public static boolean tryUpgrade(ItemStack stack, RandomSource random, double chance)
    {
        return raise(stack, random, chance, 0) > 0;
    }

    public static int tryOverMax(ItemStack stack, RandomSource random, double chance, int levelsPastMax)
    {
        return levelsPastMax < 1 ? 0 : raise(stack, random, chance, levelsPastMax);
    }

    private static int raise(ItemStack stack, RandomSource random, double chance, int levelsPastMax)
    {
        if (chance <= 0 || stack.isEmpty())
            return 0;
        DataComponentType<ItemEnchantments> type = stack.has(DataComponents.STORED_ENCHANTMENTS)
            ? DataComponents.STORED_ENCHANTMENTS : DataComponents.ENCHANTMENTS;
        ItemEnchantments enchantments = stack.getOrDefault(type, ItemEnchantments.EMPTY);
        if (enchantments.isEmpty() || random.nextDouble() >= chance)
            return 0;
        List<Holder<Enchantment>> candidates = new ArrayList<>();
        for (Holder<Enchantment> holder : enchantments.keySet())
        {
            int level = enchantments.getLevel(holder);
            int max = holder.value().getMaxLevel();
            boolean fits = levelsPastMax > 0
                ? level >= max && level < limit(max, levelsPastMax) && max > 1 && !holder.is(EnchantmentTags.CURSE)
                : level < max;
            if (fits)
                candidates.add(holder);
        }
        if (candidates.isEmpty())
            return 0;
        Holder<Enchantment> pick = candidates.get(random.nextInt(candidates.size()));
        int level = enchantments.getLevel(pick) + 1;
        if (levelsPastMax > 0)
        {
            int limit = limit(pick.value().getMaxLevel(), levelsPastMax);
            while (level < limit && random.nextDouble() < chance)
                level++;
        }
        ItemEnchantments.Mutable mutable = new ItemEnchantments.Mutable(enchantments);
        mutable.set(pick, level);
        stack.set(type, mutable.toImmutable());
        return level - enchantments.getLevel(pick);
    }

    private static int limit(int max, int levelsPastMax)
    {
        return Math.min(255, max + levelsPastMax);
    }
}
