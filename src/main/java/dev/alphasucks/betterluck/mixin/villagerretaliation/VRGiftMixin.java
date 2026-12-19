package dev.alphasucks.betterluck.mixin.villagerretaliation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

@Pseudo
@Mixin(targets = "com.jvn.villagerretaliation.event.VillagerRetaliationEvents")
public abstract class VRGiftMixin
{
    @ModifyExpressionValue(method = "tryGiveHighReputationGift", at = @At(value = "INVOKE",
        target = "Lcom/jvn/villagerretaliation/interaction/VillagerGiftPreferences;highReputationReward(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/npc/Villager;Lcom/jvn/villagerretaliation/reputation/VillagerReputationLevel;)Lnet/minecraft/world/item/ItemStack;"),
        require = 0)
    private static ItemStack betterluck$biggerGift(ItemStack gift, @Local(argsOnly = true) Player player)
    {
        if (gift.isEmpty() || !gift.isStackable() || !LuckMath.ready() || !BLConfig.VR_GIFTS.get())
            return gift;
        double extra = gift.getCount() * LuckMath.positive(LuckMath.of(player), BLConfig.VR_GIFT_PER_LUCK, BLConfig.VR_GIFT_MAX);
        // A part of an item is the chance of a whole one.
        int more = (int) Math.floor(extra + player.getRandom().nextDouble());
        if (more <= 0)
            return gift;
        LuckMath.debug("villager gift for {}: {} more than {}", player.getScoreboardName(), more, gift);
        return gift.copyWithCount(Math.min(gift.getMaxStackSize(), gift.getCount() + more));
    }
}
