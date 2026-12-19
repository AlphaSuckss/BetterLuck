package dev.alphasucks.betterluck.mixin.balloons;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.loot.HandedLoot;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;

// The loot itself comes from a /loot command with no player in it.
@Pseudo
@Mixin(targets = "net.mcreator.realmrpgballoons.procedures.TreasureBalloonInteractProcedure")
public abstract class TreasureBalloonMixin
{
    @WrapOperation(method = "execute", at = {
        @At(value = "INVOKE", target = "Lnet/mcreator/realmrpgballoons/procedures/SpawnOverworldLootProcedure;execute(Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/world/entity/Entity;)V"),
        @At(value = "INVOKE", target = "Lnet/mcreator/realmrpgballoons/procedures/SpawnTfcLootProcedure;execute(Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/world/entity/Entity;)V")
    }, require = 0)
    private static void betterluck$luckyBalloon(LevelAccessor world, Entity balloon, Operation<Void> original,
        @Local(argsOnly = true, ordinal = 1) Entity popper)
    {
        if (!(world instanceof Level level) || !(popper instanceof Player player))
        {
            original.call(world, balloon);
            return;
        }
        HandedLoot.beginBox(player, level, false);
        try
        {
            original.call(world, balloon);
        }
        finally
        {
            HandedLoot.end();
        }
    }
}
