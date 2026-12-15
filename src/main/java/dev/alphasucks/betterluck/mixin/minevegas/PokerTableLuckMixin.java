package dev.alphasucks.betterluck.mixin.minevegas;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.compat.minevegas.CasinoLuck;
import dev.alphasucks.betterluck.compat.minevegas.TableLuck;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

// Notes whose luck leans a poker round as the table starts it.
@Pseudo
@Mixin(targets = "fr.minevegas.casino.PokerTableBlockEntity")
public abstract class PokerTableLuckMixin
{
    @Inject(method = "beginRound",
        at = @At(value = "FIELD", target = "Lfr/minevegas/casino/PokerTableBlockEntity;round:Lfr/minevegas/casino/PokerRound;",
            opcode = Opcodes.PUTFIELD, shift = At.Shift.AFTER),
        require = 0)
    private void betterluck$soloLuck(CallbackInfoReturnable<Boolean> cir, @Local(argsOnly = true) ServerPlayer player)
    {
        TableLuck.startSolo(this, player, CasinoLuck.CardGame.POKER);
    }

    @Inject(method = "startGroupRound(Lnet/minecraft/server/level/ServerLevel;)V", at = @At("TAIL"), require = 0)
    private void betterluck$groupLuck(ServerLevel server, CallbackInfo ci)
    {
        TableLuck.startGroup(this, server, CasinoLuck.CardGame.POKER);
    }
}
