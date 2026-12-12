package dev.alphasucks.betterluck.mixin.farmersdelight;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.alphasucks.betterluck.compat.farmersdelight.CuttingLuck;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

@Pseudo
@Mixin(targets = "vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity")
public abstract class FDCuttingBoardMixin
{
    @Inject(method = "processStoredItemUsingTool", at = @At("HEAD"), require = 0)
    private void betterluck$begin(ItemStack tool, Player player, CallbackInfoReturnable<Boolean> cir)
    {
        CuttingLuck.begin(player);
    }

    @Inject(method = "processStoredItemUsingTool", at = @At("RETURN"), require = 0)
    private void betterluck$end(ItemStack tool, Player player, CallbackInfoReturnable<Boolean> cir)
    {
        CuttingLuck.end();
    }
}
