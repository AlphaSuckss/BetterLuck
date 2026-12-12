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
        // Over-max first, so it only takes an enchantment the table itself gave at its max level.
        if (BLConfig.ENCHANTING_OVER_MAX.get())
        {
            int added = EnchantUpgrade.tryOverMax(item, player.getRandom(), LuckMath.positive(LuckMath.of(player),
                BLConfig.ENCHANTING_OVER_MAX_PER_LUCK, BLConfig.ENCHANTING_OVER_MAX_MAX), BLConfig.ENCHANTING_LEVELS_PAST_MAX.get());
            if (added > 0)
                LuckMath.debug("enchanting table over max for {}: +{} on {}", player.getScoreboardName(), added, item);
        }
        double chance = LuckMath.positive(LuckMath.of(player), BLConfig.ENCHANTING_PER_LUCK, BLConfig.ENCHANTING_MAX);
        if (EnchantUpgrade.tryUpgrade(item, player.getRandom(), chance))
            LuckMath.debug("enchanting table upgrade for {}: {}", player.getScoreboardName(), item);
    }
}
