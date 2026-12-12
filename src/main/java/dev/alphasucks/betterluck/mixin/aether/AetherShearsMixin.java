package dev.alphasucks.betterluck.mixin.aether;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.alphasucks.betterluck.compat.aether.AetherLuck;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;

@Mixin(ShearsItem.class)
public abstract class AetherShearsMixin
{
    @Inject(method = "interactLivingEntity", at = @At("HEAD"), require = 0)
    private void betterluck$startShearing(ItemStack stack, Player player, LivingEntity target, InteractionHand hand,
        CallbackInfoReturnable<InteractionResult> cir)
    {
        if (!player.level().isClientSide)
            AetherLuck.startShearing(player);
    }

    @Inject(method = "interactLivingEntity", at = @At("RETURN"), require = 0)
    private void betterluck$stopShearing(ItemStack stack, Player player, LivingEntity target, InteractionHand hand,
        CallbackInfoReturnable<InteractionResult> cir)
    {
        AetherLuck.stopShearing();
    }
}
