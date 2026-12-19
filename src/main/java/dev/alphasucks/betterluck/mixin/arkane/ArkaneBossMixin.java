package dev.alphasucks.betterluck.mixin.arkane;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.alphasucks.betterluck.compat.arkane.ArkaneLuck;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

@Pseudo
@Mixin(targets = {
    "net.mcreator.arkanedomains.entity.CursedPharaohEntity",
    "net.mcreator.arkanedomains.entity.DarkShamanEntity",
    "net.mcreator.arkanedomains.entity.SavageDruidEntity",
    "net.mcreator.arkanedomains.entity.WarlockEntity"})
public abstract class ArkaneBossMixin
{
    @Inject(method = "die", at = @At("HEAD"), require = 0)
    private void betterluck$beginDrops(DamageSource source, CallbackInfo ci)
    {
        ArkaneLuck.begin(((LivingEntity) (Object) this).getKillCredit() instanceof Player player ? player : null, BLConfig.ARKANE_BOSSES);
    }

    @Inject(method = "die", at = @At("RETURN"), require = 0)
    private void betterluck$endDrops(DamageSource source, CallbackInfo ci)
    {
        ArkaneLuck.end();
    }
}
