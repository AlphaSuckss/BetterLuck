package dev.alphasucks.betterluck.mixin.apothic;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;

@Pseudo
@Mixin(targets = "dev.shadowsoffire.apothic_attributes.impl.AttributeEvents")
public abstract class ApothicRollsMixin
{
    @WrapOperation(method = "apothCriticalStrike", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/entity/LivingEntity;getAttributeValue(Lnet/minecraft/core/Holder;)D", ordinal = 0), require = 0)
    private double betterluck$luckyCrit(LivingEntity attacker, Holder<Attribute> critChance, Operation<Double> original)
    {
        double chance = original.call(attacker, critChance);
        if (!(attacker instanceof Player player) || !LuckMath.ready() || !BLConfig.APOTHIC_CRITS.get())
            return chance;
        return chance + LuckMath.signed(LuckMath.of(player), BLConfig.APOTHIC_CRIT_PER_LUCK, BLConfig.APOTHIC_CRIT_MAX);
    }

    @WrapOperation(method = "isDodging", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/entity/LivingEntity;getAttributeValue(Lnet/minecraft/core/Holder;)D", ordinal = 0), require = 0)
    private static double betterluck$luckyDodge(LivingEntity target, Holder<Attribute> dodgeChance, Operation<Double> original)
    {
        double chance = original.call(target, dodgeChance);
        if (!(target instanceof Player player) || !LuckMath.ready() || !BLConfig.APOTHIC_DODGES.get())
            return chance;
        return chance + LuckMath.signed(LuckMath.of(player), BLConfig.APOTHIC_DODGE_PER_LUCK, BLConfig.APOTHIC_DODGE_MAX);
    }
}
