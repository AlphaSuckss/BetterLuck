package dev.alphasucks.betterluck.mixin.exdeorum;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.compat.exdeorum.ExDeorumLuck;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.loot.LootContext;

@Pseudo
@Mixin(targets = "thedarkcolour.exdeorum.loot.CrookLootModifier")
public abstract class ExdCrookMixin
{
    @ModifyExpressionValue(method = "doApply", at = @At(value = "INVOKE",
        target = "Lthedarkcolour/exdeorum/recipe/crook/CrookRecipe;chance()F"), require = 0)
    private float betterluck$luckyCrook(float chance, @Local(argsOnly = true) LootContext context)
    {
        Player player = ExDeorumLuck.player(LuckMath.playerFrom(context), BLConfig.EXD_CROOKING);
        if (player == null)
            return chance;
        double share = LuckMath.positive(LuckMath.of(player), BLConfig.EXD_CROOK_PER_LUCK, BLConfig.EXD_CROOK_MAX);
        if (share <= 0)
            return chance;
        float changed = (float) Math.min(1.0, chance * (1 + share));
        LuckMath.debug("crook chance for {}: {} -> {}", player.getScoreboardName(), chance, changed);
        return changed;
    }
}
