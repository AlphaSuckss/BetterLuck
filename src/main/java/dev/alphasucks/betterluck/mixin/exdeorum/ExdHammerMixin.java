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
@Mixin(targets = "thedarkcolour.exdeorum.loot.HammerLootModifier")
public abstract class ExdHammerMixin
{
    @ModifyExpressionValue(method = "doApply", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/storage/loot/providers/number/NumberProvider;getInt(Lnet/minecraft/world/level/storage/loot/LootContext;)I"),
        require = 0)
    private int betterluck$luckyHammer(int amount, @Local(argsOnly = true) LootContext context)
    {
        Player player = ExDeorumLuck.player(LuckMath.playerFrom(context), BLConfig.EXD_HAMMERING);
        if (player == null)
            return amount;
        double chance = LuckMath.positive(LuckMath.of(player), BLConfig.EXD_HAMMER_PER_LUCK, BLConfig.EXD_HAMMER_MAX);
        if (chance <= 0 || context.getRandom().nextDouble() >= chance)
            return amount;
        LuckMath.debug("hammer result for {}: {} -> {}", player.getScoreboardName(), amount, amount + 1);
        return amount + 1;
    }
}
