package dev.alphasucks.betterluck.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.alphasucks.betterluck.loot.SpawnerRewards;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawner;
import net.minecraft.world.level.storage.loot.LootTable;

@Mixin(TrialSpawner.class)
public abstract class TrialSpawnerMixin
{
    @Inject(method = "ejectReward", at = @At("HEAD"))
    private void betterluck$rewardStart(ServerLevel level, BlockPos pos, ResourceKey<LootTable> table, CallbackInfo ci)
    {
        SpawnerRewards.begin(level, (TrialSpawner) (Object) this, table);
    }

    @Inject(method = "ejectReward", at = @At("RETURN"))
    private void betterluck$rewardEnd(ServerLevel level, BlockPos pos, ResourceKey<LootTable> table, CallbackInfo ci)
    {
        SpawnerRewards.end();
    }
}
