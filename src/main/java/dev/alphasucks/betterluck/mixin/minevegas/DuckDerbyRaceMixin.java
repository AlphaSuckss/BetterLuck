package dev.alphasucks.betterluck.mixin.minevegas;

import java.util.Map;
import java.util.UUID;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.compat.minevegas.CasinoLuck;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

@Pseudo
@Mixin(targets = "fr.minevegas.casino.DuckDerbyBlockEntity")
public abstract class DuckDerbyRaceMixin
{
    @Shadow
    @Final
    private Map<UUID, ?> participants;

    @ModifyExpressionValue(method = "launchPersonal(Lnet/minecraft/server/level/ServerLevel;I)V",
        at = @At(value = "INVOKE", target = "Lfr/minevegas/casino/CasinoSettings;chance(Lnet/minecraft/world/level/block/entity/BlockEntity;)I"),
        require = 0)
    private int betterluck$luckyChance(int chance, @Local(argsOnly = true) ServerLevel server)
    {
        if (this.participants.size() != 1)
            return chance;
        ServerPlayer player = server.getServer().getPlayerList().getPlayer(this.participants.keySet().iterator().next());
        return CasinoLuck.adjustChance(CasinoLuck.Game.DERBY, chance, player);
    }
}
