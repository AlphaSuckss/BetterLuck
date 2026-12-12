package dev.alphasucks.betterluck.mixin;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import net.neoforged.fml.loading.LoadingModList;

public final class BLMixinPlugin implements IMixinConfigPlugin
{
    private static final Map<String, String> COMPAT_MODS = Map.of(
        ".mixin.overgeared.", "overgeared",
        ".mixin.locks.", "locks",
        ".mixin.minevegas.", "roulettecasino",
        ".mixin.farmersdelight.", "farmersdelight",
        ".mixin.bountiful.", "bountiful");

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName)
    {
        for (Map.Entry<String, String> e : COMPAT_MODS.entrySet())
            if (mixinClassName.contains(e.getKey()))
                return isLoaded(e.getValue());
        return true;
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
