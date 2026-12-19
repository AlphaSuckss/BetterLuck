package dev.alphasucks.betterluck.mixin.alexscaves;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import dev.alphasucks.betterluck.PetTaming;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

// A Tremorzilla decides once it has finished chewing, so the roll is in its tick.
@Pseudo
@Mixin(targets = "com.github.alexmodguy.alexscaves.server.entity.living.TremorzillaEntity")
public abstract class TremorzillaTamingMixin
{
    @Shadow
    private Player lastFedPlayer;

    @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(I)I"),
        slice = @Slice(from = @At(value = "INVOKE",
            target = "Lcom/github/alexmodguy/alexscaves/server/entity/living/TremorzillaEntity;setTameAttempts(I)V")), require = 0)
    private int betterluck$luckyTaming(int roll)
    {
        return PetTaming.roll(roll, (Entity) (Object) this, this.lastFedPlayer);
    }
}
