package dev.alphasucks.betterluck.mixin.incursions;

import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import dev.alphasucks.betterluck.loot.HandedLoot;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;

@Pseudo
@Mixin(targets = "dev.incursions.Encounter")
public abstract class IncursionPayoutMixin
{
    @Shadow
    abstract List<ServerPlayer> nearby();

    // The first two numbers in payout() are how many payouts there are and which one this is.
    @WrapOperation(method = "payout", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/storage/loot/LootTable;getRandomItems(Lnet/minecraft/world/level/storage/loot/LootContext;Ljava/util/function/Consumer;)V"),
        require = 0)
    private void betterluck$luckyPayout(LootTable table, LootContext context, Consumer<ItemStack> drop, Operation<Void> original,
        @Local(ordinal = 0) int payouts, @Local(ordinal = 1) int payout)
    {
        if (!LuckMath.ready() || !BLConfig.INCURSIONS_ENABLED.get())
        {
            original.call(table, context, drop);
            return;
        }
        List<ServerPlayer> players = this.nearby();
        Player player = payouts > 1 && payout < players.size() ? players.get(payout)
            : players.stream().max(Comparator.comparingDouble(LuckMath::of)).orElse(null);
        HandedLoot.beginBox(player, context.getLevel(), false);
        try
        {
            original.call(table, context, drop);
        }
        finally
        {
            HandedLoot.end();
        }
    }
}
