package dev.alphasucks.betterluck.mixin.iceandfire;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import com.iafenvoy.iceandfire.entity.CockatriceEggEntity;
import net.minecraft.world.entity.player.Player;

@Mixin(CockatriceEggEntity.class)
public abstract class IafCockatriceEggMixin
{
    @ModifyExpressionValue(method = "onHit", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(I)I", ordinal = 0), require = 0)
    private int betterluck$luckyHatch(int roll)
    {
        if (!LuckMath.ready() || !BLConfig.IAF_ENABLED.get() || !BLConfig.IAF_COCKATRICE_EGGS.get())
            return roll;
        CockatriceEggEntity egg = (CockatriceEggEntity) (Object) this;
        if (egg.level().isClientSide || !(egg.getOwner() instanceof Player player))
            return roll;
        return LuckMath.luckyZero(roll, player, BLConfig.IAF_ROLL_PER_LUCK, BLConfig.IAF_ROLL_MAX, player.getRandom(), "cockatrice egg hatching");
    }
}
