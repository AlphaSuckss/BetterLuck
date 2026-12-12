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
        return raise(stack, random, chance, false);
    }

    public static boolean tryOverMax(ItemStack stack, RandomSource random, double chance)
    {
        return raise(stack, random, chance, true);
    }

    private static boolean raise(ItemStack stack, RandomSource random, double chance, boolean overMax)
    {
        if (chance <= 0 || stack.isEmpty())
            return false;
        DataComponentType<ItemEnchantments> type = stack.has(DataComponents.STORED_ENCHANTMENTS)
            ? DataComponents.STORED_ENCHANTMENTS : DataComponents.ENCHANTMENTS;
        ItemEnchantments enchantments = stack.getOrDefault(type, ItemEnchantments.EMPTY);
        if (enchantments.isEmpty() || random.nextDouble() >= chance)
            return false;
        List<Holder<Enchantment>> candidates = new ArrayList<>();
        for (Holder<Enchantment> holder : enchantments.keySet())
        {
            int level = enchantments.getLevel(holder);
            int max = holder.value().getMaxLevel();
            boolean fits = overMax
                ? level == max && max > 1 && max < 255 && !holder.is(EnchantmentTags.CURSE)
                : level < max;
            if (fits)
                candidates.add(holder);
        }
        if (candidates.isEmpty())
            return false;
        Holder<Enchantment> pick = candidates.get(random.nextInt(candidates.size()));
        ItemEnchantments.Mutable mutable = new ItemEnchantments.Mutable(enchantments);
        mutable.set(pick, enchantments.getLevel(pick) + 1);
        stack.set(type, mutable.toImmutable());
        return true;
    }
}
