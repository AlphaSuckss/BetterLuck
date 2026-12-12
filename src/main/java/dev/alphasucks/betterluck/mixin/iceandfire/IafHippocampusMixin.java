package dev.alphasucks.betterluck.mixin.iceandfire;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import com.iafenvoy.iceandfire.entity.HippocampusEntity;
import net.minecraft.world.entity.player.Player;

@Mixin(HippocampusEntity.class)
public abstract class IafHippocampusMixin
{
    @ModifyExpressionValue(method = "mobInteract", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(I)I", ordinal = 0), require = 0)
    private int betterluck$luckyTaming(int roll, @Local(argsOnly = true) Player player)
    {
        if (player == null || player.level().isClientSide || !LuckMath.ready() || !BLConfig.IAF_ENABLED.get() || !BLConfig.IAF_HIPPOCAMPUS.get())
            return roll;
        return LuckMath.luckyZero(roll, player, BLConfig.IAF_ROLL_PER_LUCK, BLConfig.IAF_ROLL_MAX,
            ((HippocampusEntity) (Object) this).getRandom(), "hippocampus taming");
    }
}
