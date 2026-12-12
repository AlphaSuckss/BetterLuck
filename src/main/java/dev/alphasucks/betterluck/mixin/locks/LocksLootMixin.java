package dev.alphasucks.betterluck.mixin.locks;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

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
    @Inject(method = "doApply", at = @At("RETURN"), require = 0)
    private void betterluck$luckyLockEnchants(ObjectArrayList<ItemStack> loot, LootContext context,
                                              CallbackInfoReturnable<ObjectArrayList<ItemStack>> cir)
    {
        if (!LuckMath.ready() || !BLConfig.LOCKS_ENABLED.get() || !BLConfig.LOCKS_LOOT_ENCHANTS.get())
            return;
        double chance = LuckMath.positive(LuckMath.lootLuck(context, false), BLConfig.LOCKS_LOOT_ENCHANT_PER_LUCK, BLConfig.LOCKS_LOOT_ENCHANT_MAX);
        if (chance <= 0)
            return;
        for (ItemStack stack : cir.getReturnValue())
            if ("locks".equals(BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace())
                && EnchantUpgrade.tryUpgrade(stack, context.getRandom(), chance, BLConfig.ENCHANT_UPGRADE_ALLOW_ABOVE_MAX.get()))
                LuckMath.debug("locks: loot enchant raised on {}", stack);
    }
}
