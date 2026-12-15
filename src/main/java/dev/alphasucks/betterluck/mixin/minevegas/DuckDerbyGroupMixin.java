package dev.alphasucks.betterluck.mixin.minevegas;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.compat.minevegas.GroupLuck;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.server.level.ServerLevel;

// A group duck race picks one winning lane for everyone. Each player's luck pulls toward the duck they backed.
@Pseudo
@Mixin(targets = "fr.minevegas.casino.DuckDerbyBlockEntity")
public abstract class DuckDerbyGroupMixin
{
    @Shadow
    private boolean groupRace;
    @Shadow
    @Final
    private Map<UUID, ?> participants;

    // The first nextInt in launchPersonal is the group race's winner.
    @ModifyExpressionValue(method = "launchPersonal(Lnet/minecraft/server/level/ServerLevel;I)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(I)I", ordinal = 0), require = 0)
    private int betterluck$luckyWinner(int winner, @Local(argsOnly = true) ServerLevel server)
    {
        if (!groupRace || !GroupLuck.on(BLConfig.CASINO_DERBY) || !BLConfig.CASINO_UNSET_ODDS.get())
            return winner;
        List<Double> favour = new ArrayList<>();
        List<Integer> lanes = new ArrayList<>();
        for (Map.Entry<UUID, ?> entry : participants.entrySet())
        {
            if (!(GroupLuck.component(entry.getValue(), "lane") instanceof Integer lane))
                continue;
            favour.add(GroupLuck.favour(server.getServer().getPlayerList().getPlayer(entry.getKey())));
            lanes.add(lane);
        }
        return GroupLuck.pickResult(winner, () -> server.getRandom().nextInt(4),
            favour.stream().mapToDouble(Double::doubleValue).toArray(), lanes.stream().mapToInt(Integer::intValue).toArray(),
            lane -> lane, server.getRandom(), "duck race");
    }
}
