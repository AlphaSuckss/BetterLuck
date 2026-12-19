package dev.alphasucks.betterluck.mixin.dwarfs;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.world.entity.player.Player;

// The gem is picked on the first strike. A roll under 0.1 is epic, under 0.4 rare.
@Pseudo
@Mixin(targets = "net.nyra.dwarfstyranny.block.entity.ResonantGeodeBlockEntity")
public abstract class ResonantGeodeMixin
{
    @Unique
    private Player betterluck$striker;

    @Inject(method = "strike", at = @At("HEAD"), require = 0)
    private void betterluck$beginStrike(CallbackInfo ci, @Local(argsOnly = true) Player player)
    {
        this.betterluck$striker = player;
    }

    @Inject(method = "strike", at = @At("RETURN"), require = 0)
    private void betterluck$endStrike(CallbackInfo ci)
    {
        this.betterluck$striker = null;
    }

    @ModifyExpressionValue(method = "ensureReward", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextFloat()F"), require = 0)
    private float betterluck$luckyGem(float roll)
    {
        if (this.betterluck$striker == null || !LuckMath.ready() || !BLConfig.DWARFS_ENABLED.get())
            return roll;
        return (float) LuckMath.luckyRoll(roll, this.betterluck$striker, BLConfig.DWARFS_GEM_PER_LUCK, BLConfig.DWARFS_GEM_MAX, "geode gem");
    }
}
