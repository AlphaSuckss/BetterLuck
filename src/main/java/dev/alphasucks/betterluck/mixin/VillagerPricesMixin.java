package dev.alphasucks.betterluck.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.trading.MerchantOffer;

@Mixin(Villager.class)
public abstract class VillagerPricesMixin
{
    @Inject(method = "updateSpecialPrices", at = @At("TAIL"))
    private void betterluck$luckyPrices(Player player, CallbackInfo ci)
    {
        Villager self = (Villager) (Object) this;
        if (player == null || self.level().isClientSide() || !LuckMath.ready() || !BLConfig.VILLAGERS_ENABLED.get())
            return;
        double share = LuckMath.signed(LuckMath.of(player), BLConfig.VILLAGERS_DISCOUNT_PER_LUCK, BLConfig.VILLAGERS_DISCOUNT_MAX);
        if (share == 0)
            return;
        for (MerchantOffer offer : self.getOffers())
        {
            // Toward zero: a small discount on a cheap trade rounds to nothing, rather than bad luck always adding one.
            int change = (int) (share * offer.getBaseCostA().getCount());
            if (change != 0)
                offer.addToSpecialPriceDiff(-change);
        }
        LuckMath.debug("villager prices for {}: {}% {}", player.getScoreboardName(), Math.round(Math.abs(share) * 100),
            share > 0 ? "off" : "more");
    }
}
