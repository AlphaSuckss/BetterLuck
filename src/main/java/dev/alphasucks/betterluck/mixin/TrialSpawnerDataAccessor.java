package dev.alphasucks.betterluck.mixin;

import java.util.Set;
import java.util.UUID;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerData;

@Mixin(TrialSpawnerData.class)
public interface TrialSpawnerDataAccessor
{
    @Accessor("detectedPlayers")
    Set<UUID> betterluck$detectedPlayers();
}
