package dev.alphasucks.betterluck.loot;

import java.util.ArrayList;
import java.util.List;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import dev.alphasucks.betterluck.config.StartupConfig;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

// Aquaculture fills a Neptune's Bounty as it's fished up, so luck adds to what's inside it here.
public class NeptunesBountyModifier extends LootModifier
{
    private static final ResourceLocation BOUNTY = ResourceLocation.fromNamespaceAndPath("aquaculture", "neptunes_bounty");
    private static final ResourceKey<LootTable> TABLE = ResourceKey.create(Registries.LOOT_TABLE,
        ResourceLocation.fromNamespaceAndPath("aquaculture", "box/neptunes_bounty"));
    private static final int SLOTS = 27;
    // This runs on every loot roll, so it's only looked up once.
    private static final boolean ACTIVE = ModList.get().isLoaded("aquaculture") && StartupConfig.enabled("aquaculture");

    public static final MapCodec<NeptunesBountyModifier> CODEC =
        RecordCodecBuilder.mapCodec(inst -> codecStart(inst).apply(inst, NeptunesBountyModifier::new));

    public NeptunesBountyModifier(LootItemCondition[] conditions)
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
        if (Rerolls.active() || !LuckMath.ready() || context.hasParam(LootContextParams.BLOCK_STATE) || !ACTIVE)
            return loot;
        Player player = LuckMath.playerFrom(context);
        if (player == null || LuckMath.of(player) <= 0)
            return loot;
        for (ItemStack stack : loot)
            if (stack.has(DataComponents.CONTAINER) && BOUNTY.equals(BuiltInRegistries.ITEM.getKey(stack.getItem())))
                fill(stack, player, context);
        return loot;
    }

    private static void fill(ItemStack bounty, Player player, LootContext context)
    {
        List<ItemStack> contents = new ArrayList<>();
        bounty.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).nonEmptyItemsCopy().forEach(contents::add);
        if (contents.isEmpty())
            return;
        LootTable table = context.getLevel().getServer().reloadableRegistries().getLootTable(TABLE);
        LootParams params = Rerolls.paramsFor(table, context);
        if (params == null)
            return;
        // Rolled like an opened box, keeping only the extra items.
        List<ItemStack> extras;
        HandedLoot.beginBox(player, context.getLevel(), true);
        try
        {
            table.getRandomItems(params, context.getRandom());
        }
        finally
        {
            extras = HandedLoot.end();
        }
        for (ItemStack extra : extras)
            if (contents.size() < SLOTS)
                contents.add(extra);
        bounty.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(contents));
    }
}
