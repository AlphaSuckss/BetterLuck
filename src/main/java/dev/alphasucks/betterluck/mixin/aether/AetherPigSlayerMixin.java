package dev.alphasucks.betterluck.mixin.aether;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.aetherteam.aether.loot.modifiers.PigDropsModifier;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.compat.aether.AetherLuck;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.loot.LootContext;

@Mixin(PigDropsModifier.class)
public abstract class AetherPigSlayerMixin
{
    @ModifyExpressionValue(method = "doApply", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(I)I", ordinal = 0),
        require = 0)
    private int betterluck$luckyPigSlayer(int roll, @Local(argsOnly = true) LootContext context)
    {
        Player player = AetherLuck.player(LuckMath.playerFrom(context), BLConfig.AETHER_PIG_SLAYER);
        return player == null ? roll
            : LuckMath.luckyZero(roll, player, BLConfig.AETHER_ROLL_PER_LUCK, BLConfig.AETHER_ROLL_MAX, context.getRandom(), "Pig Slayer double drops");
    }
}
