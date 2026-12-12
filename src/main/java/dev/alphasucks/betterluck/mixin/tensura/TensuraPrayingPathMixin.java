package dev.alphasucks.betterluck.mixin.tensura;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.compat.tensura.TensuraLuck;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.world.entity.player.Player;

@Pseudo
@Mixin(targets = "io.github.manasmods.tensura.block.entity.PrayingPathBlockEntity")
public abstract class TensuraPrayingPathMixin
{
    @ModifyExpressionValue(method = "getRandomSpiritLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextFloat()F",
        ordinal = 0), require = 0)
    private static float betterluck$luckySpirit(float roll, @Local(argsOnly = true) Player prayer)
    {
        Player player = TensuraLuck.player(prayer, BLConfig.TENSURA_SPIRITS);
        if (player == null)
            return roll;
        double share = TensuraLuck.value(player, BLConfig.TENSURA_SPIRIT_PER_LUCK, BLConfig.TENSURA_SPIRIT_MAX);
        if (share == 0)
            return roll;
        float changed = (float) Math.min(roll * (1 - share), 0.99999);
        LuckMath.debug("Tensura praying path roll for {}: {} -> {}", player.getScoreboardName(), roll, changed);
        return changed;
    }
}
