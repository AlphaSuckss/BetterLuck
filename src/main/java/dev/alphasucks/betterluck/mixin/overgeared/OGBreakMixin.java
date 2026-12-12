package dev.alphasucks.betterluck.mixin.overgeared;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.compat.overgeared.OvergearedLuck;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.stirdrem.overgeared.util.QualityBreak;

@Mixin(QualityBreak.class)
public abstract class OGBreakMixin
{
    @ModifyExpressionValue(method = "preventBreak",
        at = @At(value = "INVOKE", target = "Lnet/stirdrem/overgeared/util/QualityBreak;getBreakChance(Lnet/minecraft/world/item/ItemStack;)F"),
        require = 0)
    private static float betterluck$luckyBreakChance(float breakChance, @Local(argsOnly = true) LivingEntity entity)
    {
        if (!(entity instanceof Player player) || !OvergearedLuck.on())
            return breakChance;
        double save = !BLConfig.OG_BREAK_SAVE.get() ? 0 : LuckMath.signed(LuckMath.of(player), BLConfig.OG_BREAK_SAVE_PER_LUCK, BLConfig.OG_BREAK_SAVE_MAX);
        if (save == 0)
            return breakChance;
        float result = save > 0 ? (float) (breakChance * (1 - save)) : (float) (breakChance + (1 - breakChance) * -save);
        LuckMath.debug("overgeared break chance {} -> {} for {}", breakChance, result, player.getScoreboardName());
        return result;
    }
}
