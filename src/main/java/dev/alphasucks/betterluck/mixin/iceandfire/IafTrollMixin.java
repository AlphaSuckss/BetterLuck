package dev.alphasucks.betterluck.mixin.iceandfire;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import com.iafenvoy.iceandfire.entity.TrollEntity;
import net.minecraft.world.entity.player.Player;

@Mixin(TrollEntity.class)
public abstract class IafTrollMixin
{
    @ModifyExpressionValue(method = "tickDeath", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(I)I", ordinal = 0), require = 0)
    private int betterluck$luckyWeapon(int roll)
    {
        if (!LuckMath.ready() || !BLConfig.IAF_ENABLED.get() || !BLConfig.IAF_TROLL_WEAPON.get())
            return roll;
        TrollEntity troll = (TrollEntity) (Object) this;
        return troll.getKillCredit() instanceof Player player
            ? LuckMath.luckyZero(roll, player, BLConfig.IAF_ROLL_PER_LUCK, BLConfig.IAF_ROLL_MAX, troll.getRandom(), "troll weapon drop")
            : roll;
    }
}
