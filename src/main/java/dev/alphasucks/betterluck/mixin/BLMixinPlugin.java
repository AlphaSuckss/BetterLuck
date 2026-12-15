package dev.alphasucks.betterluck.mixin;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.service.MixinService;

import dev.alphasucks.betterluck.config.StartupConfig;
import net.neoforged.fml.loading.LoadingModList;

public final class BLMixinPlugin implements IMixinConfigPlugin
{
    private record Compat(String modId, String startupKey, boolean checkTargets) {}

    private static final Map<String, Compat> COMPAT_MODS = Map.ofEntries(
        Map.entry(".mixin.overgeared.", new Compat("overgeared", "overgeared", true)),
        Map.entry(".mixin.locks.", new Compat("locks", "locks", true)),
        Map.entry(".mixin.minevegas.", new Compat("roulettecasino", "minevegas", false)),
        Map.entry(".mixin.farmersdelight.", new Compat("farmersdelight", "farmersdelight", false)),
        Map.entry(".mixin.bountiful.", new Compat("bountiful", "bountiful", false)),
        Map.entry(".mixin.lootr.", new Compat("lootr", "lootr", true)),
        Map.entry(".mixin.villagerretaliation.", new Compat("villagerretaliation", "villagerretaliation", false)),
        Map.entry(".mixin.irons.", new Compat("irons_spellbooks", "ironsspellbooks", false)),
        Map.entry(".mixin.relics.", new Compat("relics", "relics", true)),
        Map.entry(".mixin.tensura.", new Compat("tensura", "tensura", false)),
        Map.entry(".mixin.iceandfire.", new Compat("iceandfire", "iceandfire", true)),
        Map.entry(".mixin.exdeorum.", new Compat("exdeorum", "exdeorum", false)),
        Map.entry(".mixin.aether.", new Compat("aether", "aether", true)),
        Map.entry(".mixin.villageroverhaul.", new Compat("villageroverhaul", "villageroverhaul", false)),
        Map.entry(".mixin.everflame.", new Compat("everflame_core", "everflamecore", true)));

    private static final Map<String, String> FEATURE_MIXINS = Map.of(
        ".mixin.BrushableBlockEntityMixin", "archaeology",
        ".mixin.TrialSpawnerMixin", "trialSpawners",
        ".mixin.TrialSpawnerDataAccessor", "trialSpawners",
        ".mixin.EnchantedItemTriggerMixin", "enchantingTable",
        ".mixin.VillagerPricesMixin", "villagerDiscount",
        ".mixin.MerchantMenuAccessor", "villagerDiscount",
        ".mixin.LootTableFillMixin", "containers",
        ".mixin.BlockBreakMixin", "containers");

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName)
    {
        for (Map.Entry<String, Compat> e : COMPAT_MODS.entrySet())
            if (mixinClassName.contains(e.getKey()))
                return isLoaded(e.getValue().modId()) && StartupConfig.enabled(e.getValue().startupKey())
                    && (!e.getValue().checkTargets() || targetExists(targetClassName, mixinClassName));
        for (Map.Entry<String, String> e : FEATURE_MIXINS.entrySet())
            if (mixinClassName.endsWith(e.getKey()))
                return StartupConfig.enabled(e.getValue());
        return true;
    }

    private static boolean targetExists(String targetClassName, String mixinClassName)
    {
        try
        {
            MixinService.getService().getBytecodeProvider().getClassNode(targetClassName);
            return true;
        }
        catch (Throwable e)
        {
            System.err.println("[Better Luck] " + targetClassName + " is missing (its mod changed?), skipping " + mixinClassName);
            return false;
        }
    }

    private static boolean isLoaded(String modId)
    {
        LoadingModList mods = LoadingModList.get();
        return mods != null && mods.getModFileById(modId) != null;
    }

    @Override
    public void onLoad(String mixinPackage) {}

    @Override
    public String getRefMapperConfig()
    {
        return null;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

    @Override
    public List<String> getMixins()
    {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
