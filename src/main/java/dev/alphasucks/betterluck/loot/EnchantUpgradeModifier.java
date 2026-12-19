package dev.alphasucks.betterluck.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import dev.alphasucks.betterluck.config.StartupConfig;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

public class EnchantUpgradeModifier extends LootModifier
{
    public static final MapCodec<EnchantUpgradeModifier> CODEC =
        RecordCodecBuilder.mapCodec(inst -> codecStart(inst).apply(inst, EnchantUpgradeModifier::new));

    public EnchantUpgradeModifier(LootItemCondition[] conditions)
    {
        super(conditions);
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec()
    {
        return CODEC;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context)
    {
        // Block drops are skipped: blocks don't drop enchanted loot, and it keeps this off every block break.
        if (Rerolls.active() || !LuckMath.ready() || !BLConfig.ENCHANT_UPGRADE_ENABLED.get()
            || context.hasParam(LootContextParams.BLOCK_STATE))
            return loot;
        double luck = LuckMath.lootLuck(context, false);
        // A pot's or broken chest's loot is rolled with no player in it: use the luck of the player breaking it.
        if (LuckMath.playerFrom(context) == null)
        {
            Player filler = ContainerFills.player(context.getLevel(), context.getQueriedLootTableId());
            if (filler != null)
                luck = Math.max(luck, LuckMath.of(filler));
        }
        double chance = LuckMath.positive(luck, BLConfig.ENCHANT_UPGRADE_PER_LUCK, BLConfig.ENCHANT_UPGRADE_MAX);
        double overMax = BLConfig.ENCHANT_UPGRADE_OVER_MAX.get()
            ? LuckMath.positive(luck, BLConfig.ENCHANT_UPGRADE_OVER_MAX_PER_LUCK, BLConfig.ENCHANT_UPGRADE_OVER_MAX_MAX) : 0;
        if (chance <= 0 && overMax <= 0)
            return loot;
        // Locks Reforged items get their own roll (locks.lootEnchantUpgrade), so skip them here when that is on.
        boolean locksHandled = locksPresent() && BLConfig.LOCKS_ENABLED.get() && BLConfig.LOCKS_LOOT_ENCHANTS.get();
        for (ItemStack stack : loot)
        {
            if (locksHandled && "locks".equals(BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace()))
                continue;
            if (EnchantUpgrade.tryOverMax(stack, context.getRandom(), overMax, BLConfig.ENCHANT_UPGRADE_LEVELS_PAST_MAX.get()) > 0)
                LuckMath.debug("enchant over max on {}", stack);
            if (EnchantUpgrade.tryUpgrade(stack, context.getRandom(), chance))
                LuckMath.debug("enchant upgrade on {}", stack);
        }
        return loot;
    }

    private static Boolean locksPresent;

    private static boolean locksPresent()
    {
        if (locksPresent == null)
            locksPresent = ModList.get().isLoaded("locks") && StartupConfig.enabled("locks");
        return locksPresent;
    }
}
