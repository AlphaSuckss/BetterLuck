package dev.alphasucks.betterluck;

import java.util.function.Supplier;

import org.slf4j.Logger;

import org.spongepowered.asm.mixin.MixinEnvironment;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;

import dev.alphasucks.betterluck.config.BLConfig;
import dev.alphasucks.betterluck.config.StartupConfig;
import dev.alphasucks.betterluck.loot.ContainerFillCondition;
import dev.alphasucks.betterluck.loot.HandedLootCondition;
import dev.alphasucks.betterluck.loot.EnchantUpgradeModifier;
import dev.alphasucks.betterluck.loot.LootTableMatchCondition;
import dev.alphasucks.betterluck.loot.LuckLootModifier;
import dev.alphasucks.betterluck.loot.NeptunesBountyModifier;
import dev.alphasucks.betterluck.loot.QuestRewardCondition;
import dev.alphasucks.betterluck.loot.TrialSpawnerRewardCondition;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

@Mod(BetterLuck.MODID)
public final class BetterLuck
{
    public static final String MODID = "betterluck";
    public static final Logger LOGGER = LogUtils.getLogger();

    private static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIERS =
        DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, MODID);
    public static final Supplier<MapCodec<LuckLootModifier>> LUCK_MODIFIER =
        LOOT_MODIFIERS.register("luck_modifier", () -> LuckLootModifier.CODEC);
    public static final Supplier<MapCodec<EnchantUpgradeModifier>> ENCHANT_UPGRADE =
        LOOT_MODIFIERS.register("enchant_upgrade", () -> EnchantUpgradeModifier.CODEC);
    public static final Supplier<MapCodec<NeptunesBountyModifier>> NEPTUNES_BOUNTY =
        LOOT_MODIFIERS.register("neptunes_bounty", () -> NeptunesBountyModifier.CODEC);

    private static final DeferredRegister<LootItemConditionType> LOOT_CONDITIONS =
        DeferredRegister.create(Registries.LOOT_CONDITION_TYPE, MODID);
    public static final Supplier<LootItemConditionType> LOOT_TABLE_MATCH =
        LOOT_CONDITIONS.register("loot_table_match", () -> LootTableMatchCondition.TYPE);
    public static final Supplier<LootItemConditionType> TRIAL_SPAWNER_REWARD =
        LOOT_CONDITIONS.register("trial_spawner_reward", () -> TrialSpawnerRewardCondition.TYPE);
    public static final Supplier<LootItemConditionType> QUEST_REWARD =
        LOOT_CONDITIONS.register("quest_reward", () -> QuestRewardCondition.TYPE);
    public static final Supplier<LootItemConditionType> CONTAINER_FILL =
        LOOT_CONDITIONS.register("container_fill", () -> ContainerFillCondition.TYPE);
    public static final Supplier<LootItemConditionType> HANDED_LOOT =
        LOOT_CONDITIONS.register("handed_loot", () -> HandedLootCondition.TYPE);

    public BetterLuck(IEventBus modBus, ModContainer container)
    {
        LOOT_MODIFIERS.register(modBus);
        LOOT_CONDITIONS.register(modBus);
        container.registerConfig(ModConfig.Type.SERVER, BLConfig.SPEC);
        modBus.addListener(BetterLuck::commonSetup);
        if (StartupConfig.enabled("villagerDiscount"))
        {
            // Lowest priority, so the discount lands after any other mod has set the prices for this screen.
            NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, TraderLuck::onOpen);
            NeoForge.EVENT_BUS.addListener(TraderLuck::onClose);
        }
        if (Boolean.getBoolean("betterluck.audit"))
            NeoForge.EVENT_BUS.addListener((ServerStartedEvent e) -> {
                LOGGER.info("Better Luck: auditing mixins (dev run)");
                MixinEnvironment.getCurrentEnvironment().audit();
            });
    }

    private static void commonSetup(FMLCommonSetupEvent event)
    {
        event.enqueueWork(() -> {
            initCompat("cobblemon", "cobblemon.CobblemonCompat");
            initCompat("curios", "curios.CuriosCompat");
            initCompat("accessories", "accessories.AccessoriesCompat");
            // ManasCore's crit chance event (Tensura is built on ManasCore); under Tensura's startup switch.
            if (ModList.get().isLoaded("tensura"))
                initCompat("manascore_attribute", "tensura", "tensura.TensuraCrits");
        });
    }

    private static void initCompat(String modId, String className)
    {
        initCompat(modId, modId, className);
    }

    private static void initCompat(String modId, String startupKey, String className)
    {
        if (!ModList.get().isLoaded(modId))
            return;
        if (!StartupConfig.enabled(startupKey))
        {
            LOGGER.info("Better Luck: {} compat switched off in betterluck-startup.toml", modId);
            return;
        }
        try
        {
            Class.forName("dev.alphasucks.betterluck.compat." + className).getMethod("init").invoke(null);
            LOGGER.info("Better Luck: {} compat on", modId);
        }
        catch (ReflectiveOperationException | LinkageError e)
        {
            LOGGER.warn("Better Luck: could not start {} compat, skipping it", modId, e);
        }
    }
}
