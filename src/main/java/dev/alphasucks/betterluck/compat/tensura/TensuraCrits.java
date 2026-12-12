package dev.alphasucks.betterluck.compat.tensura;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import dev.architectury.event.EventResult;
import io.github.manasmods.manascore.attribute.api.AttributeEvents;
import net.minecraft.world.entity.player.Player;

public final class TensuraCrits
{
    private TensuraCrits() {}

    public static void init()
    {
        AttributeEvents.CRITICAL_ATTACK_CHANCE_EVENT.register((attacker, target, damage, multiplier, chance) -> {
            if (attacker instanceof Player player && !player.level().isClientSide && LuckMath.ready() && BLConfig.TENSURA_ENABLED.get()
                && BLConfig.TENSURA_CRITS.get())
            {
                double bonus = LuckMath.signed(LuckMath.of(player), BLConfig.TENSURA_CRIT_PER_LUCK, BLConfig.TENSURA_CRIT_MAX);
                if (bonus != 0)
                {
                    double changed = Math.clamp(chance.get() + bonus, 0, 1);
                    LuckMath.debug("crit chance for {}: {} -> {}", player.getScoreboardName(), chance.get(), changed);
                    chance.set(changed);
                }
            }
            return EventResult.pass();
        });
    }
}
