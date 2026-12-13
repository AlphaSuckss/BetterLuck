package dev.alphasucks.betterluck.mixin.villageroverhaul;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.alphasucks.betterluck.TraderLuck;
import net.minecraft.world.entity.Entity;

// Villager Overhaul sets prices from a saved starting point for a few seconds after the trade screen opens. The luck
// discount is taken off while it does, so it never saves the discount, and put back after.
@Pseudo
@Mixin(targets = "org.z2six.villageroverhaul.server.VillagerGenerosityOfferService")
public abstract class VOGenerosityMixin
{
    @Inject(method = "normalizeAndApply", at = @At("HEAD"), require = 0)
    private static void betterluck$pause(Entity entity, CallbackInfoReturnable<Boolean> cir)
    {
        TraderLuck.pause(entity);
    }

    @Inject(method = "normalizeAndApply", at = @At("RETURN"), require = 0)
    private static void betterluck$resume(Entity entity, CallbackInfoReturnable<Boolean> cir)
    {
        TraderLuck.resume(entity);
    }
}
