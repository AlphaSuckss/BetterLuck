package dev.alphasucks.betterluck.mixin.aether;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.aetherteam.aether.item.combat.HolystoneSwordItem;
import com.aetherteam.aether.item.combat.abilities.weapon.HolystoneWeapon;

import dev.alphasucks.betterluck.compat.aether.AetherLuck;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

@Mixin(HolystoneSwordItem.class)
public abstract class AetherHolystoneSwordMixin
{
    @Inject(method = "hurtEnemy", at = @At(value = "INVOKE",
        target = "Lcom/aetherteam/aether/item/combat/HolystoneSwordItem;dropAmbrosium(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/LivingEntity;)V",
        shift = At.Shift.AFTER), require = 0)
    private void betterluck$luckyAmbrosium(ItemStack stack, LivingEntity target, LivingEntity attacker, CallbackInfoReturnable<Boolean> cir)
    {
        Player player = AetherLuck.player(attacker, BLConfig.AETHER_HOLYSTONE);
        if (player != null && AetherLuck.anotherTry(player, BLConfig.AETHER_AMBROSIUM_PER_LUCK, BLConfig.AETHER_AMBROSIUM_MAX, "Holystone sword ambrosium"))
            ((HolystoneWeapon) this).dropAmbrosium(target, attacker);
    }
}
