package dev.alphasucks.betterluck.mixin.irons;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.world.level.storage.loot.LootContext;

@Pseudo
@Mixin(targets = "io.redspace.ironsspellbooks.loot.RandomizeSpellFunction")
public abstract class IronsScrollQualityMixin
{
    @ModifyExpressionValue(method = "run", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/storage/loot/providers/number/NumberProvider;getFloat(Lnet/minecraft/world/level/storage/loot/LootContext;)F"),
        require = 0)
    private float betterluck$luckyQuality(float quality, @Local(argsOnly = true) LootContext context)
    {
        if (!LuckMath.ready() || !BLConfig.IRONS_ENABLED.get())
            return quality;
        double bonus = LuckMath.signed(LuckMath.lootLuck(context, false), BLConfig.IRONS_QUALITY_PER_LUCK, BLConfig.IRONS_QUALITY_MAX);
        if (bonus == 0)
            return quality;
        // Never past the spell's max level (quality 1) or below level 1 (quality 0), unless the table itself went there.
        float lucky = bonus > 0 ? Math.min(quality + (float) bonus, Math.max(quality, 1.0f))
            : Math.max(quality + (float) bonus, Math.min(quality, 0.0f));
        LuckMath.debug("Iron's spell quality {} -> {}", quality, lucky);
        return lucky;
    }
}
