package dev.alphasucks.betterluck.mixin.arkane;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.compat.arkane.ArkaneLuck;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.world.entity.player.Player;

@Pseudo
@Mixin(targets = {
    "net.mcreator.arkanedomains.block.AncientJarBlock",
    "net.mcreator.arkanedomains.block.SeedsJarBlock",
    "net.mcreator.arkanedomains.block.AncientAmphoraBlock"})
public abstract class ArkaneJarMixin
{
    @Inject(method = "onDestroyedByPlayer", at = @At("HEAD"), require = 0)
    private void betterluck$beginDrops(CallbackInfoReturnable<Boolean> cir, @Local(argsOnly = true) Player player)
    {
        ArkaneLuck.begin(player, BLConfig.ARKANE_JARS);
    }

    @Inject(method = "onDestroyedByPlayer", at = @At("RETURN"), require = 0)
    private void betterluck$endDrops(CallbackInfoReturnable<Boolean> cir)
    {
        ArkaneLuck.end();
    }
}
