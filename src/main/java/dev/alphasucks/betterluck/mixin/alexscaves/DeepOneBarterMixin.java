package dev.alphasucks.betterluck.mixin.alexscaves;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.alphasucks.betterluck.loot.Bartering;
import dev.alphasucks.betterluck.loot.HandedLoot;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

@Pseudo
@Mixin(targets = "com.github.alexmodguy.alexscaves.server.entity.living.DeepOneBaseEntity")
public abstract class DeepOneBarterMixin
{
    @Inject(method = "generateBarterLoot", at = @At("HEAD"), require = 0)
    private void betterluck$beginBarter(CallbackInfoReturnable<List<ItemStack>> cir)
    {
        HandedLoot.beginBarter(((Entity) (Object) this).level());
    }

    // The altar holds one item, so extra ones drop on top of it.
    @Inject(method = "generateBarterLoot", at = @At("RETURN"), require = 0)
    private void betterluck$endBarter(CallbackInfoReturnable<List<ItemStack>> cir)
    {
        Entity self = (Entity) (Object) this;
        List<ItemStack> extras = HandedLoot.end();
        BlockPos altar = Bartering.altar(self);
        if (altar == null)
            altar = self.blockPosition();
        for (ItemStack extra : extras)
            Containers.dropItemStack(self.level(), altar.getX(), altar.getY() + 1, altar.getZ(), extra);
    }
}
