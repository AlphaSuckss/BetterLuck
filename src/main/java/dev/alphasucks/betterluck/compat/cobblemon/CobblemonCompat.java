package dev.alphasucks.betterluck.compat.cobblemon;

import java.util.List;

import com.cobblemon.mod.common.api.Priority;
import com.cobblemon.mod.common.api.drop.DropEntry;
import com.cobblemon.mod.common.api.events.CobblemonEvents;
import com.cobblemon.mod.common.api.events.drops.LootDroppedEvent;
import com.cobblemon.mod.common.api.events.pokemon.ShinyChanceCalculationEvent;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.pokemon.Pokemon;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import kotlin.jvm.functions.Function3;
import net.minecraft.server.level.ServerPlayer;

public final class CobblemonCompat
{
    private CobblemonCompat() {}

    private static boolean on()
    {
        return LuckMath.ready() && BLConfig.COBBLEMON_ENABLED.get();
    }

    public static void init()
    {
        CobblemonEvents.SHINY_CHANCE_CALCULATION.subscribe(Priority.NORMAL, CobblemonCompat::onShinyChance);
        CobblemonEvents.LOOT_DROPPED.subscribe(Priority.NORMAL, CobblemonCompat::onLootDropped);
    }

    private static void onShinyChance(ShinyChanceCalculationEvent event)
    {
        event.addModificationFunction((Function3<Float, ServerPlayer, Pokemon, Float>) (rate, player, pokemon) -> {
            if (player == null || !on())
                return rate;
            double boost = !BLConfig.COBBLEMON_SHINY.get() ? 0 : LuckMath.signed(LuckMath.of(player), BLConfig.COBBLEMON_SHINY_PER_LUCK, BLConfig.COBBLEMON_SHINY_MAX);
            if (boost == 0)
                return rate;
            float result = boost > 0 ? (float) (rate / (1 + boost)) : (float) (rate * (1 - boost));
            LuckMath.debug("cobblemon shiny rate 1/{} -> 1/{} for {}", rate, result, player.getScoreboardName());
            return result;
        });
    }

    private static void onLootDropped(LootDroppedEvent event)
    {
        ServerPlayer player = event.getPlayer();
        if (player == null || !on())
            return;
        double chance = !BLConfig.COBBLEMON_DROPS.get() ? 0 : LuckMath.positive(LuckMath.of(player), BLConfig.COBBLEMON_DROP_PER_LUCK, BLConfig.COBBLEMON_DROP_MAX);
        if (chance <= 0 || player.getRandom().nextDouble() >= chance)
            return;
        Pokemon pokemon = event.getEntity() instanceof PokemonEntity entity ? entity.getPokemon() : null;
        List<DropEntry> extra = event.getTable().getDrops(event.getTable().getAmount(), pokemon);
        event.getDrops().addAll(extra);
        LuckMath.debug("cobblemon extra drop roll for {}: {} more", player.getScoreboardName(), extra.size());
    }
}
