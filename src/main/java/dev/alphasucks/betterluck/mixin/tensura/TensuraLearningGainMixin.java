package dev.alphasucks.betterluck.mixin.tensura;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.compat.tensura.TensuraLuck;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

@Pseudo
@Mixin(targets = "io.github.manasmods.tensura.ability.TensuraSkill")
public abstract class TensuraLearningGainMixin
{
    @WrapOperation(method = "getDefaultLearningIncrement", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(II)I"),
        require = 0)
    private int betterluck$luckyGain(RandomSource random, int low, int high, Operation<Integer> original, @Local(argsOnly = true) LivingEntity learner)
    {
        int roll = original.call(random, low, high);
        Player player = TensuraLuck.player(learner, BLConfig.TENSURA_LEARNING);
        if (player == null)
            return roll;
        double chance = TensuraLuck.value(player, BLConfig.TENSURA_LEARNING_PER_LUCK, BLConfig.TENSURA_LEARNING_MAX);
        if (chance == 0 || random.nextDouble() >= Math.abs(chance))
            return roll;
        int second = original.call(random, low, high);
        int kept = chance > 0 ? Math.max(roll, second) : Math.min(roll, second);
        LuckMath.debug("Tensura learning gain for {}: rolled {} and {}, kept {}", player.getScoreboardName(), roll, second, kept);
        return kept;
    }
}
