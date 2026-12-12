package dev.alphasucks.betterluck.mixin.aether;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.aetherteam.aether.entity.passive.Sheepuff;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.compat.aether.AetherLuck;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;

@Mixin(Sheepuff.class)
public abstract class AetherSheepuffMixin
{
    @WrapOperation(method = "shear", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(I)I", ordinal = 0), require = 0)
    private int betterluck$luckyWool(RandomSource random, int bound, Operation<Integer> original)
    {
        int roll = original.call(random, bound);
        Player player = AetherLuck.player(AetherLuck.shearer(), BLConfig.AETHER_SHEEPUFF);
        if (player == null)
            return roll;
        double chance = LuckMath.signed(LuckMath.of(player), BLConfig.AETHER_WOOL_PER_LUCK, BLConfig.AETHER_WOOL_MAX);
        if (chance == 0 || random.nextDouble() >= Math.abs(chance))
            return roll;
        int second = original.call(random, bound);
        int kept = chance > 0 ? Math.max(roll, second) : Math.min(roll, second);
        LuckMath.debug("Sheepuff wool for {}: rolled {} and {}, kept {}", player.getScoreboardName(), roll, second, kept);
        return kept;
    }
}
