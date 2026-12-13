package dev.alphasucks.betterluck.mixin.villageroverhaul;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.alphasucks.betterluck.TraderLuck;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.Villager;

// Villager Overhaul can rebuild the offers here, copying each price onto the new ones.
@Pseudo
@Mixin(targets = "org.z2six.villageroverhaul.logic.HoarderOffers")
public abstract class VOHoarderOffersMixin
{
    @Inject(method = "normalizeOffers", at = @At("HEAD"), require = 0)
    private static void betterluck$pause(Villager villager, ServerPlayer player, CallbackInfoReturnable<Boolean> cir)
    {
        TraderLuck.pause(villager);
    }

    @Inject(method = "normalizeOffers", at = @At("RETURN"), require = 0)
    private static void betterluck$resume(Villager villager, ServerPlayer player, CallbackInfoReturnable<Boolean> cir)
    {
        TraderLuck.resume(villager);
    }
}
