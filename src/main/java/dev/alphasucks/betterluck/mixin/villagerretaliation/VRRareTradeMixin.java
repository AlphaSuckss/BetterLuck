package dev.alphasucks.betterluck.mixin.villagerretaliation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;

@Pseudo
@Mixin(targets = "com.jvn.villagerretaliation.trade.SkillTradeOfferFactory")
public abstract class VRRareTradeMixin
{
    @WrapOperation(method = "createOfferSelection", at = @At(value = "INVOKE",
        target = "Lcom/jvn/villagerretaliation/trade/SkillTradeOfferFactory;passesChance(Lcom/jvn/villagerretaliation/trade/SkillTradeScalingContext;Lnet/minecraft/util/RandomSource;)Z"),
        require = 0)
    private static boolean betterluck$luckyTrade(@Coerce Object trade, RandomSource random, Operation<Boolean> original,
        @Local(argsOnly = true) AbstractVillager villager)
    {
        boolean offered = original.call(trade, random);
        if (!LuckMath.ready() || !BLConfig.VR_RARE_TRADES.get())
            return offered;
        // Trades are worked out just before the screen opens or just after it closes, so it's often the player next to them.
        Player player = villager.getTradingPlayer();
        if (player == null)
            player = villager.level().getNearestPlayer(villager, 16);
        return LuckMath.anotherTry(offered, () -> original.call(trade, random), player, BLConfig.VR_TRADE_PER_LUCK, BLConfig.VR_TRADE_MAX,
            random, "rare trade");
    }
}
