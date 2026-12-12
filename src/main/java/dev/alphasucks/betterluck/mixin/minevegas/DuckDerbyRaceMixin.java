package dev.alphasucks.betterluck.mixin.minevegas;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;

import dev.alphasucks.betterluck.compat.minevegas.CasinoLuck;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

@Pseudo
@Mixin(targets = "fr.minevegas.casino.DuckDerbyBlockEntity")
public abstract class DuckDerbyRaceMixin
{
    @ModifyExpressionValue(method = "launchPersonal(Lnet/minecraft/server/level/ServerLevel;I)V",
        at = @At(value = "INVOKE", target = "Lfr/minevegas/casino/CasinoSettings;chance(Lnet/minecraft/world/level/block/entity/BlockEntity;)I"),
        require = 0)
    private int betterluck$luckyChance(int chance, @Local(argsOnly = true) ServerLevel server,
                                       @Share("luckyChance") LocalRef<int[]> adjusted)
    {
        int[] known = adjusted.get();
        if (known != null && known[0] == chance)
            return known[1];
        Map<?, ?> participants = betterluck$participants(this);
        if (participants == null || participants.size() != 1 || !(participants.keySet().iterator().next() instanceof UUID id))
            return chance;
        ServerPlayer player = server.getServer().getPlayerList().getPlayer(id);
        int result = CasinoLuck.adjustChance(CasinoLuck.Game.DERBY, chance, player);
        adjusted.set(new int[] {chance, result});
        return result;
    }

    private static Field betterluck$participantsField;
    private static boolean betterluck$participantsMissing;

    @Nullable
    private static Map<?, ?> betterluck$participants(Object derby)
    {
        try
        {
            if (betterluck$participantsField == null)
            {
                if (betterluck$participantsMissing)
                    return null;
                Field field = null;
                for (Class<?> c = derby.getClass(); c != null && field == null; c = c.getSuperclass())
                    for (Field f : c.getDeclaredFields())
                        if (f.getName().equals("participants") && Map.class.isAssignableFrom(f.getType()))
                            field = f;
                if (field == null)
                {
                    betterluck$participantsMissing = true;
                    return null;
                }
                field.setAccessible(true);
                betterluck$participantsField = field;
            }
            return (Map<?, ?>) betterluck$participantsField.get(derby);
        }
        catch (ReflectiveOperationException | RuntimeException e)
        {
            betterluck$participantsMissing = true;
            return null;
        }
    }
}
