package dev.alphasucks.betterluck.mixin.alexscaves;

import java.util.UUID;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.alphasucks.betterluck.loot.Bartering;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

// Deep Ones trade for what's on the altar. A player who uses it puts the item down first and then counts as having used
// it; a Deep One does it the other way round. So whatever changes the item clears the payer, and a hopper never has one.
@Pseudo
@Mixin(targets = "com.github.alexmodguy.alexscaves.server.block.blockentity.AbyssalAltarBlockEntity")
public abstract class AbyssalAltarMixin
{
    @Unique
    private UUID betterluck$payer;

    @Inject(method = "setItem", at = @At("HEAD"), require = 0)
    private void betterluck$itemChanged(int slot, ItemStack stack, CallbackInfo ci)
    {
        this.betterluck$payer = null;
    }

    @Inject(method = "onEntityInteract", at = @At("HEAD"), require = 0)
    private void betterluck$used(LivingEntity user, boolean taking, CallbackInfo ci)
    {
        if (user.level().isClientSide())
            return;
        if (user instanceof Player)
            this.betterluck$payer = user.getUUID();
        else if (taking)
            Bartering.pay(user, this.betterluck$payer, ((BlockEntity) (Object) this).getBlockPos());
    }
}
