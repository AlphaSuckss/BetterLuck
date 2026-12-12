package dev.alphasucks.betterluck.mixin.overgeared;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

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
    @Inject(method = "doApply", at = @At("RETURN"), require = 0)
    private void betterluck$luckyLootQuality(ObjectArrayList<ItemStack> loot, LootContext context,
                                             CallbackInfoReturnable<ObjectArrayList<ItemStack>> cir)
    {
        if (!OvergearedLuck.on())
            return;
        double chance = !BLConfig.OG_LOOT_BUMP.get() ? 0 : LuckMath.signed(LuckMath.lootLuck(context, false), BLConfig.OG_LOOT_BUMP_PER_LUCK, BLConfig.OG_LOOT_BUMP_MAX);
        if (chance == 0)
            return;
        for (ItemStack stack : cir.getReturnValue())
        {
            ForgingQuality quality = stack.get(ModComponents.FORGING_QUALITY.get());
            ForgingQuality result = OvergearedLuck.step(quality, chance, context.getRandom());
            if (result != quality)
            {
                stack.set(ModComponents.FORGING_QUALITY.get(), result);
                LuckMath.debug("overgeared loot quality {} -> {}", quality, result);
            }
        }
    }
}
