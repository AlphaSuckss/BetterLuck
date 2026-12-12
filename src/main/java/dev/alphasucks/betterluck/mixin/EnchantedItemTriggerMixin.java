package dev.alphasucks.betterluck.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import dev.alphasucks.betterluck.loot.EnchantUpgrade;
import net.minecraft.advancements.critereon.EnchantedItemTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

@Mixin(EnchantedItemTrigger.class)
public abstract class EnchantedItemTriggerMixin
{
    @Inject(method = "trigger", at = @At("HEAD"))
    private void betterluck$luckyEnchant(ServerPlayer player, ItemStack item, int levelsSpent, CallbackInfo ci)
    {
        if (!LuckMath.ready() || !BLConfig.ENCHANTING_ENABLED.get())
            return;
        double chance = LuckMath.positive(LuckMath.of(player), BLConfig.ENCHANTING_PER_LUCK, BLConfig.ENCHANTING_MAX);
        if (EnchantUpgrade.tryUpgrade(item, player.getRandom(), chance, BLConfig.ENCHANTING_ALLOW_ABOVE_MAX.get()))
            LuckMath.debug("enchanting table upgrade for {}: {}", player.getScoreboardName(), item);
    }
}
