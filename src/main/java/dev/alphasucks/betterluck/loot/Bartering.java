package dev.alphasucks.betterluck.loot;

import java.util.Collections;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

// Minecraft rolls a barter about six seconds after the piglin takes the gold and no longer knows who gave it, so the
// giver is remembered here. Gold nobody threw (a dispenser, a hopper) clears it. Alex's Caves' Deep Ones work the same
// way, but are paid on an altar.
public final class Bartering
{
    private record Payment(UUID player, @Nullable BlockPos altar) {}

    private static final Map<Entity, Payment> PAYMENTS = Collections.synchronizedMap(new WeakHashMap<>());

    private Bartering() {}

    public static void gaveGold(Entity piglin, @Nullable Entity giver)
    {
        pay(piglin, giver instanceof Player ? giver.getUUID() : null, null);
    }

    public static void pay(Entity trader, @Nullable UUID player, @Nullable BlockPos altar)
    {
        if (player == null)
            PAYMENTS.remove(trader);
        else
            PAYMENTS.put(trader, new Payment(player, altar));
    }

    @Nullable
    public static Player giver(@Nullable Entity trader)
    {
        Payment payment = trader == null ? null : PAYMENTS.get(trader);
        return payment == null ? null : trader.level().getPlayerByUUID(payment.player());
    }

    @Nullable
    public static BlockPos altar(Entity trader)
    {
        Payment payment = PAYMENTS.get(trader);
        return payment == null ? null : payment.altar();
    }
}
