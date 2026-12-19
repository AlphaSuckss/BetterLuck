package dev.alphasucks.betterluck.loot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.LootTableIdCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

public class LuckLootModifier extends LootModifier
{
    private static final Map<String, BLConfig.LootProfile> PROFILES = Map.of(
        "chests", BLConfig.CHESTS,
        "entities", BLConfig.ENTITIES,
        "fortune", BLConfig.FORTUNE,
        "fishing", BLConfig.FISHING,
        "quests", BLConfig.QUESTS,
        "spawners", BLConfig.SPAWNERS,
        "bartering", BLConfig.BARTERING,
        "boxes", BLConfig.BOXES,
        "pots", BLConfig.POTS);

    private static final Codec<String> PROFILE = Codec.STRING.validate(s -> PROFILES.containsKey(s)
        ? DataResult.success(s)
        : DataResult.error(() -> "Unknown Better Luck profile " + s + ", expected one of " + PROFILES.keySet()));

    public static final MapCodec<LuckLootModifier> CODEC = RecordCodecBuilder.mapCodec(inst -> codecStart(inst).and(inst.group(
        PROFILE.fieldOf("profile").forGetter(m -> m.profileName),
        Codec.INT.optionalFieldOf("roll").forGetter(m -> m.roll),
        Codec.INT.optionalFieldOf("per").forGetter(m -> m.per),
        Codec.FLOAT.optionalFieldOf("chance").forGetter(m -> m.chance),
        Codec.INT.optionalFieldOf("saturation").forGetter(m -> m.saturation)
    )).apply(inst, LuckLootModifier::new));

    private final String profileName;
    private final BLConfig.LootProfile profile;
    private final Optional<Integer> roll;
    private final Optional<Integer> per;
    private final Optional<Float> chance;
    private final Optional<Integer> saturation;

    public LuckLootModifier(LootItemCondition[] conditions, String profile, Optional<Integer> roll, Optional<Integer> per,
                            Optional<Float> chance, Optional<Integer> saturation)
    {
        super(conditions);
        this.profileName = profile;
        this.profile = PROFILES.get(profile);
        this.roll = roll;
        this.per = per;
        this.chance = chance;
        this.saturation = saturation;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec()
    {
        return CODEC;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context)
    {
        if (Rerolls.active() || !LuckMath.ready() || !BLConfig.LOOT_ENABLED.get() || !this.profile.enabled.get())
            return generatedLoot;
        // A Villager Retaliation quest reward usually has no loot table id of its own: use the reward's id and table.
        QuestRewards.Quest quest = this.profile == BLConfig.QUESTS ? QuestRewards.current(context.getLevel()) : null;
        if (quest != null && !isQuestRoll(quest, context.getQueriedLootTableId()))
            return generatedLoot;
        ResourceLocation tableId = quest != null ? quest.id() : context.getQueriedLootTableId();
        if (tableId == null || context.getLevel().getServer() == null)
            return generatedLoot;

        boolean spawner = this.profile == BLConfig.SPAWNERS;
        double luck = (spawner ? LuckMath.of(SpawnerRewards.current(context.getLevel()))
            : LuckMath.lootLuck(context, this.profile == BLConfig.FISHING)) - BLConfig.LOOT_LUCK_OFFSET.get();
        // A pot's loot is rolled with no player in it: use the luck of the player breaking the pot.
        if (this.profile == BLConfig.CHESTS && LuckMath.playerFrom(context) == null)
        {
            Player filler = ContainerFills.player(context.getLevel(), tableId);
            if (filler != null)
                luck = Math.max(luck, LuckMath.of(filler) - BLConfig.LOOT_LUCK_OFFSET.get());
        }
        // A barter only knows the piglin: use the luck of the player who gave it the gold.
        if (this.profile == BLConfig.BARTERING)
            luck = Math.max(luck, LuckMath.of(Bartering.giver(context.getParamOrNull(LootContextParams.THIS_ENTITY))) - BLConfig.LOOT_LUCK_OFFSET.get());
        if (this.profile == BLConfig.BOXES)
            luck = Math.max(luck, LuckMath.of(HandedLoot.player(context.getLevel())) - BLConfig.LOOT_LUCK_OFFSET.get());
        if (luck <= 0 || BLConfig.isTableBlacklisted(tableId))
            return generatedLoot;
        // When Silk Touch takes the pot itself, another roll would copy it.
        if (this.profile == BLConfig.POTS && silkTouch(context) && generatedLoot.stream().anyMatch(s -> s.getItem() instanceof BlockItem))
            return generatedLoot;

        int per = Math.max(1, this.per.orElseGet(this.profile.per::get));
        int roll = Math.max(0, this.roll.orElseGet(this.profile.roll::get));
        float chance = this.chance.orElseGet(() -> this.profile.chance.get().floatValue());
        int saturation = this.saturation.orElseGet(this.profile.saturation::get);
        RandomSource random = context.getRandom();

        int extra = extraRolls(luck, per, roll, chance, random);
        if (LuckMath.debugOn())
            LuckMath.debug("{} on {}: luck {} -> {} extra rolls", this.profileName, tableId, luck, extra);
        if (extra <= 0)
            return generatedLoot;

        LootTable table = quest != null && quest.table() != null ? quest.table()
            : context.getLevel().getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, tableId));
        if (table == LootTable.EMPTY)
        {
            LuckMath.debug("{}: no loot table to roll again, skipping", tableId);
            return generatedLoot;
        }
        LootParams params = Rerolls.paramsFor(table, context);
        if (params == null)
        {
            LuckMath.debug("{}: could not rebuild the roll's parameters, skipping", tableId);
            return generatedLoot;
        }

        boolean bossKill = this.profile == BLConfig.ENTITIES
            && context.getParamOrNull(LootContextParams.THIS_ENTITY) instanceof Entity entity && BLConfig.isBoss(entity.getType());

        // As in Useful Luck: each extra roll rolls the table once and keeps up to `extra` of what came out, so one
        // luck point adds a single item and high luck adds close to whole extra rolls.
        ObjectArrayList<ItemStack> result = new ObjectArrayList<>();
        for (int i = 0; i < extra; i++)
        {
            List<ItemStack> rolled = new ArrayList<>(Rerolls.roll(table, params, context));
            // The blacklist also covers what the roll's tag entries and other mods' loot modifiers added.
            rolled.removeIf(s -> s.isEmpty() || BLConfig.isBlacklisted(s.getItem()));
            if (spawner)
                rolled.removeIf(s -> s.is(Items.TRIAL_KEY) || s.is(Items.OMINOUS_TRIAL_KEY));
            List<ItemStack> picked = new ArrayList<>();
            for (int n = 0; n < extra && !rolled.isEmpty(); n++)
                // A copy, so merging never grows a stack another mod may still hold on to.
                picked.add(rolled.remove(random.nextInt(rolled.size())).copy());
            mergeLoot(result, picked);
        }

        if (bossKill)
            limitUniques(result, generatedLoot, BLConfig.ENTITIES.bossUniqueLimit.get());
        if (saturation > 0 && result.size() > saturation)
            thin(result, saturation, random);

        // A mod that only uses the first item of its roll gets the normal loot back and hands out the extras itself.
        if ((this.profile == BLConfig.BOXES || this.profile == BLConfig.BARTERING)
            && HandedLoot.keepApart(context.getLevel(), splitOversized(result)))
            return generatedLoot;

        // Extras that won't fit in the container being filled drop beside it rather than being lost.
        int room = this.profile == BLConfig.CHESTS ? ContainerFills.roomForExtras(context.getLevel(), tableId, generatedLoot.size()) : -1;
        if (room >= 0)
        {
            // Splitting shrinks the merged stacks in place, so carry on with the split list.
            result = splitOversized(result);
            if (result.size() > room)
            {
                ContainerFills.spill(context.getLevel(), new ArrayList<>(result.subList(room, result.size())));
                result = new ObjectArrayList<>(result.subList(0, room));
            }
        }

        // Merge the normal loot in after thinning so it is never thinned out.
        mergeLoot(result, generatedLoot);
        return splitOversized(result);
    }

    public static int extraRolls(double luck, int per, int roll, float chance, RandomSource random)
    {
        int steps = (int) Math.min((long) Math.floor(luck / per) * roll, BLConfig.LOOT_MAX_EXTRA_ROLLS.get());
        if (chance >= 1)
            return steps;
        int extra = 0;
        for (int i = 0; i < steps; i++)
            if (random.nextFloat() < chance)
                extra++;
        return extra;
    }

    private static boolean silkTouch(LootContext context)
    {
        ItemStack tool = context.getParamOrNull(LootContextParams.TOOL);
        return tool != null && context.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(Enchantments.SILK_TOUCH)
            .map(silk -> tool.getEnchantmentLevel(silk) > 0).orElse(false);
    }

    // Drops extra weapons, trophies and other unstackable items past the limit. What the boss dropped by itself counts
    // towards it and always stays.
    private static void limitUniques(List<ItemStack> extras, List<ItemStack> normal, int limit)
    {
        Map<Kind, Integer> count = new HashMap<>();
        for (ItemStack stack : normal)
            if (stack.getMaxStackSize() == 1)
                count.merge(Kind.of(stack), 1, Integer::sum);
        extras.removeIf(stack -> stack.getMaxStackSize() == 1 && count.merge(Kind.of(stack), 1, Integer::sum) > limit);
    }

    private static boolean isQuestRoll(QuestRewards.Quest quest, ResourceLocation queried)
    {
        if (queried == null || LootTableIdCondition.UNKNOWN_LOOT_TABLE.equals(queried) || queried.equals(quest.id()))
            return true;
        return quest.table() != null && queried.equals(quest.table().getLootTableId());
    }

    private record Kind(Item item, Object stored, Object potion, Object instrument, Object stew)
    {
        static Kind of(ItemStack stack)
        {
            return new Kind(stack.getItem(), stack.get(DataComponents.STORED_ENCHANTMENTS), stack.get(DataComponents.POTION_CONTENTS),
                stack.get(DataComponents.INSTRUMENT), stack.get(DataComponents.SUSPICIOUS_STEW_EFFECTS));
        }
    }

    private static void thin(ObjectArrayList<ItemStack> result, int saturation, RandomSource random)
    {
        Map<Kind, List<Integer>> indices = new HashMap<>();
        for (int i = 0; i < result.size(); i++)
        {
            ItemStack stack = result.get(i);
            if (!stack.isStackable())
                indices.computeIfAbsent(Kind.of(stack), k -> new ArrayList<>()).add(i);
        }
        int total = result.size();
        float base = total <= saturation * 1.25 ? 0.10f : total <= saturation * 2 ? 0.20f : 0.30f;
        List<Integer> remove = new ArrayList<>();
        int left = total;
        outer:
        for (List<Integer> copies : indices.values())
        {
            if (copies.size() < 2)
                continue;
            float p = Math.min(base * (copies.size() - 1), 0.95f);
            for (int j = 0; j < copies.size() - 1; j++)
            {
                if (random.nextFloat() < p)
                {
                    remove.add(copies.get(j));
                    if (--left <= saturation)
                        break outer;
                }
            }
        }
        remove.sort(Collections.reverseOrder());
        for (int i : remove)
            result.remove(i);
    }

    static void mergeLoot(ObjectArrayList<ItemStack> into, List<ItemStack> from)
    {
        for (ItemStack item : from)
        {
            if (item == null || item.isEmpty())
                continue;
            // Unstackable items never merge, so they skip the search.
            boolean merged = false;
            if (item.isStackable())
                for (ItemStack existing : into)
                {
                    if (existing.getItem() == item.getItem() && existing.isStackable()
                        && ItemStack.isSameItemSameComponents(existing, item))
                    {
                        existing.grow(item.getCount());
                        merged = true;
                        break;
                    }
                }
            if (!merged)
                into.add(item);
        }
    }

    private static ObjectArrayList<ItemStack> splitOversized(ObjectArrayList<ItemStack> loot)
    {
        ObjectArrayList<ItemStack> out = new ObjectArrayList<>(loot.size());
        for (ItemStack stack : loot)
        {
            int max = Math.max(1, stack.getMaxStackSize());
            while (stack.getCount() > max)
                out.add(stack.split(max));
            if (!stack.isEmpty())
                out.add(stack);
        }
        return out;
    }
}
