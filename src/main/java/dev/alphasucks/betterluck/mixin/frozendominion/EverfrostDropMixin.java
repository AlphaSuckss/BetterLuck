package dev.alphasucks.betterluck.mixin.frozendominion;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

@Pseudo
@Mixin(targets = "com.jastkub.frozenfortress.event.RareSpoils")
public abstract class EverfrostDropMixin
{
    @ModifyExpressionValue(method = "onDrops", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextDouble()D"), require = 0)
    private static double betterluck$luckyArmour(double roll, @Local(argsOnly = true) LivingDropsEvent event)
    {
        if (!LuckMath.ready() || !BLConfig.FROZEN_DOMINION_ENABLED.get() || !BLConfig.FROZEN_EVERFROST.get())
            return roll;
        // A pet's kill counts as its owner's, as it does for the drop itself.
        Entity killer = event.getSource().getEntity();
        if (killer instanceof OwnableEntity pet)
            killer = pet.getOwner();
        return killer instanceof Player player
            ? LuckMath.luckyRoll(roll, player, BLConfig.FROZEN_EVERFROST_PER_LUCK, BLConfig.FROZEN_EVERFROST_MAX, "Everfrost armour") : roll;
    }
}
