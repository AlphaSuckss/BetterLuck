package dev.alphasucks.betterluck.mixin.netherexp;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import dev.alphasucks.betterluck.loot.ContainerFills;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;

// Lighting the chest fills it without saying who lit it.
@Pseudo
@Mixin(targets = "net.jadenxgamer.netherexp.core.block.BrazierChestBlock")
public abstract class BrazierChestMixin
{
    @Inject(method = "useItemOn", at = @At("HEAD"), require = 0)
    private void betterluck$beginUse(CallbackInfoReturnable<ItemInteractionResult> cir, @Local(argsOnly = true) Player player)
    {
        if (!player.level().isClientSide() && LuckMath.ready() && BLConfig.NETHEREXP_ENABLED.get())
            ContainerFills.beginUse(player);
    }

    @Inject(method = "useItemOn", at = @At("RETURN"), require = 0)
    private void betterluck$endUse(CallbackInfoReturnable<ItemInteractionResult> cir)
    {
        ContainerFills.endUse();
    }
}
