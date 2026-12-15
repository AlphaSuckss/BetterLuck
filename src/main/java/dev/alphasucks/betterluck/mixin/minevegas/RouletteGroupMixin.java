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

import dev.alphasucks.betterluck.compat.minevegas.CasinoLuck;
import dev.alphasucks.betterluck.compat.minevegas.TableLuck;
import dev.alphasucks.betterluck.config.BLConfig;
import fr.minevegas.casino.DerbyLobby;
import net.minecraft.server.level.ServerLevel;

// Group roulette spins one pocket for everyone. Each pocket is leaned by the luck of every player
// whose colour it pays.
@Pseudo
@Mixin(targets = "fr.minevegas.casino.RouletteGroup")
public abstract class RouletteGroupMixin
{
    @Shadow
    @Final
    private Map<UUID, ?> entries;

    @ModifyExpressionValue(method = "launch", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(I)I"),
        require = 0)
    private int betterluck$luckyPocket(int pocket, @Local(argsOnly = true) ServerLevel server)
    {
        if (!TableLuck.groupOn(BLConfig.CASINO_ROULETTE) || !BLConfig.CASINO_UNSET_ODDS.get())
            return pocket;
        List<Double> lean = new ArrayList<>();
        List<Integer> lanes = new ArrayList<>();
        for (Map.Entry<UUID, ?> entry : entries.entrySet())
        {
            if (!(TableLuck.component(entry.getValue(), "member") instanceof DerbyLobby.Member member))
                continue;
            lean.add(CasinoLuck.lean(server.getServer().getPlayerList().getPlayer(entry.getKey())));
            lanes.add(member.lane());
        }
        return TableLuck.pickShared(pocket, 37,
            lean.stream().mapToDouble(Double::doubleValue).toArray(), lanes.stream().mapToInt(Integer::intValue).toArray(),
            RouletteGroupMixin::betterluck$colour, server.getRandom(), "roulette");
    }

    // Same colours as MineVegas's wheel: 0 is green (2), even pockets 1, odd pockets 0.
    private static int betterluck$colour(int pocket)
    {
        return pocket == 0 ? 2 : (pocket & 1) == 0 ? 1 : 0;
    }
}
