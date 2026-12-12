package dev.alphasucks.betterluck.mixin.exdeorum;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.compat.exdeorum.ExDeorumLuck;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;

@Pseudo
@Mixin(targets = "thedarkcolour.exdeorum.blockentity.logic.SieveLogic")
public abstract class ExdSieveRollMixin
{
    @WrapOperation(method = "getResultAmount", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/storage/loot/providers/number/NumberProvider;getInt(Lnet/minecraft/world/level/storage/loot/LootContext;)I",
        ordinal = 0), require = 0)
    private int betterluck$luckySieve(NumberProvider amount, LootContext context, Operation<Integer> original)
    {
        int rolled = original.call(amount, context);
        Player player = ExDeorumLuck.player(ExDeorumLuck.sifter(), BLConfig.EXD_SIEVING);
        if (player == null)
            return rolled;
        double chance = LuckMath.positive(LuckMath.of(player), BLConfig.EXD_SIEVE_PER_LUCK, BLConfig.EXD_SIEVE_MAX);
        if (chance <= 0 || context.getRandom().nextDouble() >= chance)
            return rolled;
        int extra = original.call(amount, context);
        LuckMath.debug("sieve result for {}: {} + {} from a second roll", player.getScoreboardName(), rolled, extra);
        return rolled + extra;
    }
}
