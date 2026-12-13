package dev.alphasucks.betterluck.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.alphasucks.betterluck.loot.ContainerFills;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;

// A decorated pot rolls its loot only when it breaks, with no player given; this tells Better Luck who broke it.
@Mixin(ServerPlayerGameMode.class)
public abstract class BlockBreakMixin
{
    @Shadow
    @Final
    protected ServerPlayer player;

    @Inject(method = "destroyBlock", at = @At("HEAD"))
    private void betterluck$breakStart(BlockPos pos, CallbackInfoReturnable<Boolean> cir)
    {
        ContainerFills.beginBreak(this.player);
    }

    @Inject(method = "destroyBlock", at = @At("RETURN"))
    private void betterluck$breakEnd(BlockPos pos, CallbackInfoReturnable<Boolean> cir)
    {
        ContainerFills.endBreak();
    }
}
