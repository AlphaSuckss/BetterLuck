package dev.alphasucks.betterluck.mixin.exdeorum;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.alphasucks.betterluck.compat.exdeorum.ExDeorumLuck;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

@Pseudo
@Mixin(targets = "thedarkcolour.exdeorum.blockentity.AbstractSieveBlockEntity")
public abstract class ExdSieveUseMixin
{
    @Inject(method = "useItemOn", at = @At("HEAD"), require = 0)
    private void betterluck$startSifting(Level level, Player player, ItemStack stack, InteractionHand hand,
        CallbackInfoReturnable<ItemInteractionResult> cir)
    {
        if (!level.isClientSide)
            ExDeorumLuck.startSifting(player);
    }

    @Inject(method = "useItemOn", at = @At("RETURN"), require = 0)
    private void betterluck$stopSifting(Level level, Player player, ItemStack stack, InteractionHand hand,
        CallbackInfoReturnable<ItemInteractionResult> cir)
    {
        ExDeorumLuck.stopSifting();
    }
}
