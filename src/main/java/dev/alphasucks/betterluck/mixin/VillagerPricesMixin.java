package dev.alphasucks.betterluck.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.TraderLuck;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;

@Mixin(Villager.class)
public abstract class VillagerPricesMixin
{
    @Inject(method = "updateSpecialPrices", at = @At("TAIL"))
    private void betterluck$luckyPrices(Player player, CallbackInfo ci)
    {
        Villager self = (Villager) (Object) this;
        if (player == null || self.level().isClientSide() || !LuckMath.ready() || !BLConfig.VILLAGERS_ENABLED.get()
            || TraderLuck.villagerOverhaul())
            return;
        TraderLuck.discount(player, self.getOffers(), "villager");
    }
}
