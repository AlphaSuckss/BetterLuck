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

// Notes whose luck leans a blackjack or baccarat round as the table starts it.
@Pseudo
@Mixin(targets = "fr.minevegas.casino.BlackjackTableBlockEntity")
public abstract class BlackjackTableLuckMixin
{
    @Inject(method = "beginRound",
        at = @At(value = "FIELD", target = "Lfr/minevegas/casino/BlackjackTableBlockEntity;round:Lfr/minevegas/casino/BlackjackRound;",
            opcode = Opcodes.PUTFIELD, shift = At.Shift.AFTER),
        require = 0)
    private void betterluck$soloLuck(CallbackInfoReturnable<Boolean> cir, @Local(argsOnly = true) ServerPlayer player)
    {
        TableLuck.startSolo(this, player, CasinoLuck.isBaccarat(this) ? CasinoLuck.CardGame.BACCARAT : CasinoLuck.CardGame.BLACKJACK);
    }

    @Inject(method = "startGroupRound(Lnet/minecraft/server/level/ServerLevel;)V", at = @At("TAIL"), require = 0)
    private void betterluck$groupLuck(ServerLevel server, CallbackInfo ci)
    {
        TableLuck.startGroup(this, server, CasinoLuck.isBaccarat(this) ? CasinoLuck.CardGame.BACCARAT : CasinoLuck.CardGame.BLACKJACK);
    }
}
