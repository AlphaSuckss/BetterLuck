package dev.alphasucks.betterluck.mixin.aether;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.aetherteam.aether.item.combat.loot.CandyCaneSwordItem;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.compat.aether.AetherLuck;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

@Mixin(CandyCaneSwordItem.class)
public abstract class AetherCandyCaneMixin
{
    @ModifyExpressionValue(method = "hurtEnemy", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextBoolean()Z"), require = 0)
    private boolean betterluck$luckyCandyCane(boolean hit, @Local(argsOnly = true, ordinal = 1) LivingEntity attacker)
    {
        Player player = AetherLuck.player(attacker, BLConfig.AETHER_CANDY_CANE);
        return player == null ? hit
            : LuckMath.luckyHit(hit, player, BLConfig.AETHER_ROLL_PER_LUCK, BLConfig.AETHER_ROLL_MAX, player.getRandom(), "candy cane drop");
    }
}
