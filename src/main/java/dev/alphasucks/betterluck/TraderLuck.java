package dev.alphasucks.betterluck;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.WeakHashMap;

import dev.alphasucks.betterluck.config.BLConfig;
import dev.alphasucks.betterluck.mixin.MerchantMenuAccessor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;

public final class TraderLuck
{
    // What each trader's prices were lowered by, to put back when the player stops trading.
    private static final Map<AbstractVillager, Map<MerchantOffer, Integer>> APPLIED = new WeakHashMap<>();
    // Traders whose discount Better Luck manages while the screen is open, and who it's for.
    private static final Map<AbstractVillager, Player> TRADING = new WeakHashMap<>();
    private static Boolean villagerOverhaul;

    private TraderLuck() {}

    // Villager Overhaul sets villager prices again once the trade screen is open, which would drop the discount, so
    // with it installed villagers get theirs from the trade screen instead of in updateSpecialPrices.
    public static boolean villagerOverhaul()
    {
        if (villagerOverhaul == null)
            villagerOverhaul = ModList.get().isLoaded("villageroverhaul");
        return villagerOverhaul;
    }

    public static Map<MerchantOffer, Integer> discount(Player player, MerchantOffers offers, String who)
    {
        Map<MerchantOffer, Integer> changes = new IdentityHashMap<>();
        double share = LuckMath.signed(LuckMath.of(player), BLConfig.VILLAGERS_DISCOUNT_PER_LUCK, BLConfig.VILLAGERS_DISCOUNT_MAX);
        if (share == 0)
            return changes;
        for (MerchantOffer offer : offers)
        {
            // Toward zero: a small discount on a cheap trade rounds to nothing, rather than bad luck always adding one.
            int change = (int) (share * offer.getBaseCostA().getCount());
            if (change != 0)
            {
                offer.addToSpecialPriceDiff(-change);
                changes.put(offer, change);
            }
        }
        LuckMath.debug("{} prices for {}: {}% {}", who, player.getScoreboardName(), Math.round(Math.abs(share) * 100),
            share > 0 ? "off" : "more");
        return changes;
    }

    public static void onOpen(PlayerContainerEvent.Open event)
    {
        if (!(event.getContainer() instanceof MerchantMenu menu) || !(((MerchantMenuAccessor) menu).betterluck$trader() instanceof AbstractVillager trader))
            return;
        Player player = event.getEntity();
        if (player.level().isClientSide() || !LuckMath.ready() || !BLConfig.VILLAGERS_ENABLED.get())
            return;
        if (trader instanceof Villager ? !villagerOverhaul() : !BLConfig.VILLAGERS_OTHER_TRADERS.get() || !isOtherTrader(trader))
            return;
        TRADING.put(trader, player);
        apply(trader, player);
    }

    public static void onClose(PlayerContainerEvent.Close event)
    {
        if (event.getContainer() instanceof MerchantMenu menu && ((MerchantMenuAccessor) menu).betterluck$trader() instanceof AbstractVillager trader)
        {
            TRADING.remove(trader);
            // A villager resets its prices itself when trading stops, so there's nothing to put back.
            if (trader instanceof Villager)
                APPLIED.remove(trader);
            else
                restore(trader);
        }
    }

    // Another mod is about to set this trader's prices: take the discount off first.
    public static void pause(Object entity)
    {
        if (entity instanceof AbstractVillager trader && TRADING.containsKey(trader))
            restore(trader);
    }

    // ...and put it back once that mod is done.
    public static void resume(Object entity)
    {
        if (entity instanceof AbstractVillager trader && TRADING.get(trader) instanceof Player player && trader.getTradingPlayer() == player)
            apply(trader, player);
    }

    private static void apply(AbstractVillager trader, Player player)
    {
        restore(trader);
        Map<MerchantOffer, Integer> changes = discount(player, trader.getOffers(), trader instanceof Villager ? "villager" : "trader");
        if (!changes.isEmpty())
            APPLIED.put(trader, changes);
    }

    private static void restore(AbstractVillager trader)
    {
        Map<MerchantOffer, Integer> changes = APPLIED.remove(trader);
        if (changes != null)
            changes.forEach((offer, change) -> offer.addToSpecialPriceDiff(change));
    }

    private static boolean isOtherTrader(AbstractVillager trader)
    {
        return trader instanceof WanderingTrader
            || BuiltInRegistries.ENTITY_TYPE.getKey(trader.getType()).getNamespace().equals("visitingvillagers");
    }
}
