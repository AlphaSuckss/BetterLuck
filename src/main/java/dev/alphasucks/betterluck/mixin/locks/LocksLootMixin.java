package dev.alphasucks.betterluck.mixin.locks;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import dev.alphasucks.betterluck.loot.EnchantUpgrade;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import melonslise.locks.common.loot.LocksLootModifier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;

@Mixin(LocksLootModifier.class)
public abstract class LocksLootMixin
{
    @Inject(method = "doApply", at = @At("HEAD"), require = 0)
    private void betterluck$noteExisting(ObjectArrayList<ItemStack> loot, LootContext context,
                                         CallbackInfoReturnable<ObjectArrayList<ItemStack>> cir,
                                         @Share("existing") LocalRef<Set<ItemStack>> existing)
    {
        Set<ItemStack> set = Collections.newSetFromMap(new IdentityHashMap<>());
        set.addAll(loot);
        existing.set(set);
    }

    @Inject(method = "doApply", at = @At("RETURN"), require = 0)
    private void betterluck$luckyLockEnchants(ObjectArrayList<ItemStack> loot, LootContext context,
                                              CallbackInfoReturnable<ObjectArrayList<ItemStack>> cir,
                                              @Share("existing") LocalRef<Set<ItemStack>> existing)
    {
        if (!LuckMath.ready() || !BLConfig.LOCKS_ENABLED.get() || !BLConfig.LOCKS_LOOT_ENCHANTS.get())
            return;
        double luck = LuckMath.lootLuck(context, false);
        double chance = LuckMath.positive(luck, BLConfig.LOCKS_LOOT_ENCHANT_PER_LUCK, BLConfig.LOCKS_LOOT_ENCHANT_MAX);
        // One level past the max uses the enchanted loot settings ([loot.enchantUpgrade] overMax).
        double overMax = BLConfig.ENCHANT_UPGRADE_OVER_MAX.get()
            ? LuckMath.positive(luck, BLConfig.ENCHANT_UPGRADE_OVER_MAX_PER_LUCK, BLConfig.ENCHANT_UPGRADE_OVER_MAX_MAX) : 0;
        if (chance <= 0 && overMax <= 0)
            return;
        Set<ItemStack> before = existing.get();
        for (ItemStack stack : cir.getReturnValue())
        {
            if ((before != null && before.contains(stack)) || !"locks".equals(BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace()))
                continue;
            if (EnchantUpgrade.tryOverMax(stack, context.getRandom(), overMax, BLConfig.ENCHANT_UPGRADE_LEVELS_PAST_MAX.get()) > 0)
                LuckMath.debug("locks: loot enchant over max on {}", stack);
            if (EnchantUpgrade.tryUpgrade(stack, context.getRandom(), chance))
                LuckMath.debug("locks: loot enchant raised on {}", stack);
        }
    }
}
