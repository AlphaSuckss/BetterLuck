package dev.alphasucks.betterluck.mixin.iceandfire;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import com.iafenvoy.iceandfire.entity.PixieEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;

@Mixin(PixieEntity.class)
public abstract class IafPixieMixin
{
    @ModifyExpressionValue(method = "hurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(I)I", ordinal = 0), require = 0)
    private int betterluck$luckyGrab(int roll, @Local(argsOnly = true) DamageSource source)
    {
        if (!LuckMath.ready() || !BLConfig.IAF_ENABLED.get() || !BLConfig.IAF_PIXIES.get())
            return roll;
        return source.getEntity() instanceof Player player
            ? LuckMath.luckyZero(roll, player, BLConfig.IAF_ROLL_PER_LUCK, BLConfig.IAF_ROLL_MAX,
                ((PixieEntity) (Object) this).getRandom(), "pixie dropping its stolen item")
            : roll;
    }
}
