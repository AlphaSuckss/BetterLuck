package dev.alphasucks.betterluck.mixin.overgeared;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.compat.overgeared.OvergearedLuck;
import dev.alphasucks.betterluck.config.BLConfig;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.stirdrem.overgeared.ForgingQuality;
import net.stirdrem.overgeared.components.ModComponents;
import net.stirdrem.overgeared.loot.QualityLootModifier;

@Mixin(QualityLootModifier.class)
public abstract class OGLootMixin
{
    @Inject(method = "doApply", at = @At("HEAD"), require = 0)
    private void betterluck$noteUnrated(ObjectArrayList<ItemStack> loot, LootContext context,
                                        CallbackInfoReturnable<ObjectArrayList<ItemStack>> cir,
                                        @Share("unrated") LocalRef<Set<ItemStack>> unrated)
    {
        // Overgeared's modifier runs on every loot roll; only look closer when luck will change something.
        if (!OvergearedLuck.on() || !BLConfig.OG_LOOT_BUMP.get() || loot.isEmpty()
            || LuckMath.signed(LuckMath.lootLuck(context, false), BLConfig.OG_LOOT_BUMP_PER_LUCK, BLConfig.OG_LOOT_BUMP_MAX) == 0)
            return;
        Set<ItemStack> set = Collections.newSetFromMap(new IdentityHashMap<>());
        for (ItemStack stack : loot)
            if (!stack.has(ModComponents.FORGING_QUALITY.get()))
                set.add(stack);
        unrated.set(set);
    }

    @Inject(method = "doApply", at = @At("RETURN"), require = 0)
    private void betterluck$luckyLootQuality(ObjectArrayList<ItemStack> loot, LootContext context,
                                             CallbackInfoReturnable<ObjectArrayList<ItemStack>> cir,
                                             @Share("unrated") LocalRef<Set<ItemStack>> unrated)
    {
        Set<ItemStack> fresh = unrated.get();
        if (fresh == null || fresh.isEmpty())
            return;
        double chance = LuckMath.signed(LuckMath.lootLuck(context, false), BLConfig.OG_LOOT_BUMP_PER_LUCK, BLConfig.OG_LOOT_BUMP_MAX);
        if (chance == 0)
            return;
        for (ItemStack stack : cir.getReturnValue())
        {
            if (!fresh.contains(stack))
                continue;
            ForgingQuality quality = stack.get(ModComponents.FORGING_QUALITY.get());
            if (quality == null)
                continue;
            ForgingQuality result = OvergearedLuck.step(quality, chance, context.getRandom());
            if (result != quality)
            {
                stack.set(ModComponents.FORGING_QUALITY.get(), result);
                LuckMath.debug("overgeared loot quality {} -> {}", quality, result);
            }
        }
    }
}
