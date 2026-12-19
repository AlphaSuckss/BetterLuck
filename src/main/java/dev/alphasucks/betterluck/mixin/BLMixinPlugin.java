package dev.alphasucks.betterluck.mixin;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.objectweb.asm.Handle;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.InvokeDynamicInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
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
        Map.entry(".mixin.everflame.", new Compat("everflame_core", "everflamecore", true)),
        Map.entry(".mixin.recased.", new Compat("recased", "recased", true)),
        Map.entry(".mixin.aquaculture.", new Compat("aquaculture", "aquaculture", false)),
        Map.entry(".mixin.balloons.", new Compat("realmrpg_balloons", "treasureballoons", false)),
        Map.entry(".mixin.alexscaves.", new Compat("alexscaves", "alexscaves", false)),
        Map.entry(".mixin.arkane.", new Compat("arkane_domains", "arkanedomains", false)),
        Map.entry(".mixin.thesift.", new Compat("the_sift", "thesift", false)),
        Map.entry(".mixin.wab.", new Compat("wan_ancient_beasts", "wanancientbeasts", false)),
        Map.entry(".mixin.dwarfs.", new Compat("dwarfs_tyranny", "dwarfstyranny", false)),
        Map.entry(".mixin.netherexp.", new Compat("netherexp", "netherexpansion", false)),
        Map.entry(".mixin.gateway.", new Compat("gateway_of_doom", "gatewayofdoom", true)),
        Map.entry(".mixin.incursions.", new Compat("incursions", "incursions", false)),
        Map.entry(".mixin.frozendominion.", new Compat("frozen_dominion", "frozendominion", false)),
        Map.entry(".mixin.remnants.", new Compat("ancient_remnants", "ancientremnants", false)),
        Map.entry(".mixin.echoes.", new Compat("eoh", "echoesofhorizon", false)),
        Map.entry(".mixin.apothic.", new Compat("apothic_attributes", "apothicattributes", false)));

    private static final Map<String, String> FEATURE_MIXINS = Map.ofEntries(
        Map.entry(".mixin.BrushableBlockEntityMixin", "archaeology"),
        Map.entry(".mixin.TrialSpawnerMixin", "trialSpawners"),
        Map.entry(".mixin.TrialSpawnerDataAccessor", "trialSpawners"),
        Map.entry(".mixin.EnchantedItemTriggerMixin", "enchantingTable"),
        Map.entry(".mixin.VillagerPricesMixin", "villagerDiscount"),
        Map.entry(".mixin.MerchantMenuAccessor", "villagerDiscount"),
        Map.entry(".mixin.LootTableFillMixin", "containers"),
        Map.entry(".mixin.BlockBreakMixin", "containers"),
        Map.entry(".mixin.PiglinAiMixin", "piglinBartering"),
        Map.entry(".mixin.PetTamingMixin", "petTaming"),
        Map.entry(".mixin.NewtTamingMixin", "petTaming"));

    // Where each mod keeps its pets. The game logs a warning for every one it can't find, so pets from mods that aren't
    // installed are left out.
    private static final Map<String, String> PET_MODS = Map.ofEntries(
        Map.entry("com.github.alexmodguy.alexscaves.", "alexscaves"),
        Map.entry("com.jastkub.frozenfortress.", "frozen_dominion"),
        Map.entry("goblinstyranny.", "goblins_tyranny"),
        Map.entry("mielon.thesift.", "the_sift"),
        Map.entry("net.mcreator.arkanedomains.", "arkane_domains"),
        Map.entry("net.mcreator.mutateditems.", "mutated_items"),
        Map.entry("net.mcreator.sweetyarchaeology.", "sweety_archaeology"),
        Map.entry("net.mehvahdjukaar.courier_owls.", "courier_owls"),
        Map.entry("net.miauczel.legendary_monsters.", "legendary_monsters"),
        Map.entry("net.vayns.echoesofhorizon.", "eoh"),
        Map.entry("net.wanmine.wab.", "wan_ancient_beasts"),
        Map.entry("the_great_outdoors.", "the_great_outdoors"));

    // Compats whose code calls into the other mod directly. Before applying, every field, method and class we use from
    // it is looked up in the installed jar; if an update renamed or removed one, that compat is skipped instead of
    // crashing the game when the code runs.
    private record Linked(String[] packages, String[] helpers) {}

    private static final Map<String, Linked> LINKED = Map.of(
        ".mixin.minevegas.", new Linked(new String[] {"fr/minevegas/", "fr/mehdi/"},
            new String[] {"dev.alphasucks.betterluck.compat.minevegas.CasinoLuck", "dev.alphasucks.betterluck.compat.minevegas.TableLuck"}),
        ".mixin.everflame.", new Linked(new String[] {"dev/alphasucks/everflamecore/"},
            new String[] {"dev.alphasucks.betterluck.compat.everflame.HoldemLuck"}),
        ".mixin.recased.", new Linked(new String[] {"net/mint_gaming_studios/recased/"}, new String[0]),
        ".mixin.gateway.", new Linked(new String[] {"de/mrstilu2k6/gateway_of_doom/"}, new String[0]));

    private static final Map<String, Boolean> LINKS_OK = new ConcurrentHashMap<>();
    private static final String SHADOW = "Lorg/spongepowered/asm/mixin/Shadow;";
    private static final String INJECT = "Lorg/spongepowered/asm/mixin/injection/Inject;";

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName)
    {
        for (Map.Entry<String, Compat> e : COMPAT_MODS.entrySet())
            if (mixinClassName.contains(e.getKey()))
                return isLoaded(e.getValue().modId()) && StartupConfig.enabled(e.getValue().startupKey())
                    && (!e.getValue().checkTargets() || targetExists(targetClassName, mixinClassName))
                    && linksResolve(e.getKey(), targetClassName, mixinClassName);
        for (Map.Entry<String, String> e : FEATURE_MIXINS.entrySet())
            if (mixinClassName.endsWith(e.getKey()))
                return StartupConfig.enabled(e.getValue()) && petModLoaded(targetClassName);
        return true;
    }

    private static boolean petModLoaded(String targetClassName)
    {
        for (Map.Entry<String, String> e : PET_MODS.entrySet())
            if (targetClassName.startsWith(e.getKey()))
                return isLoaded(e.getValue());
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

    private static boolean linksResolve(String compat, String targetClassName, String mixinClassName)
    {
        Linked linked = LINKED.get(compat);
        ClassNode mixin = node(mixinClassName.replace('.', '/'));
        if (linked == null && (mixin == null || !canClash(mixin)))
            return true;
        ClassNode target = node(targetClassName.replace('.', '/'));
        // A target from another version of the mod (MineVegas 1.0 vs 1.1) is simply not there: skip it quietly.
        if (target == null)
            return false;
        if (mixin != null && !fits(mixin, target))
            return skip(targetClassName, mixinClassName);
        if (linked == null)
            return true;
        boolean helpers = LINKS_OK.computeIfAbsent(compat, k ->
        {
            for (String helper : linked.helpers())
                if (!refsResolve(helper.replace('.', '/'), linked.packages()))
                    return false;
            return true;
        });
        return helpers && refsResolve(mixinClassName.replace('.', '/'), linked.packages()) || skip(targetClassName, mixinClassName);
    }

    private static boolean skip(String targetClassName, String mixinClassName)
    {
        System.err.println("[Better Luck] " + targetClassName + " no longer has what Better Luck needs (its mod changed?), skipping " + mixinClassName);
        return false;
    }

    // A hook whose call is gone is skipped by itself. A @Shadow member that is gone, or an @Inject into a method that now
    // takes or returns something else, would stop the game instead, so only mixins with one of those are looked at.
    private static boolean canClash(ClassNode mixin)
    {
        return mixin.fields.stream().anyMatch(f -> annotation(SHADOW, f.visibleAnnotations, f.invisibleAnnotations) != null)
            || mixin.methods.stream().anyMatch(m -> annotation(SHADOW, m.visibleAnnotations, m.invisibleAnnotations) != null
                || annotation(INJECT, m.visibleAnnotations, m.invisibleAnnotations) != null);
    }

    private static boolean fits(ClassNode mixin, ClassNode target)
    {
        for (FieldNode f : mixin.fields)
            if (annotation(SHADOW, f.visibleAnnotations, f.invisibleAnnotations) != null
                && target.fields.stream().noneMatch(t -> t.name.equals(f.name) && t.desc.equals(f.desc)))
                return miss(mixin.name, target.name + "." + f.name);
        for (MethodNode m : mixin.methods)
        {
            if (annotation(SHADOW, m.visibleAnnotations, m.invisibleAnnotations) != null
                && target.methods.stream().noneMatch(t -> t.name.equals(m.name) && t.desc.equals(m.desc)))
                return miss(mixin.name, target.name + "." + m.name);
            AnnotationNode inject = annotation(INJECT, m.visibleAnnotations, m.invisibleAnnotations);
            if (inject == null)
                continue;
            for (int i = 0; i + 1 < inject.values.size(); i += 2)
                if (inject.values.get(i).equals("method") && inject.values.get(i + 1) instanceof List<?> names)
                    for (MethodNode t : target.methods)
                        if (names.contains(t.name) && !injectable(m, t))
                            return miss(mixin.name, target.name + "." + t.name + " as it was");
        }
        return true;
    }

    // An @Inject handler takes either none or all of the target's arguments, then the callback.
    private static boolean injectable(MethodNode handler, MethodNode target)
    {
        boolean returns = Type.getReturnType(target.desc) != Type.VOID_TYPE;
        String callback = returns ? "Lorg/spongepowered/asm/mixin/injection/callback/CallbackInfoReturnable;" : "Lorg/spongepowered/asm/mixin/injection/callback/CallbackInfo;";
        String all = target.desc.substring(0, target.desc.indexOf(')'));
        return (handler.desc.startsWith("(" + callback) || handler.desc.startsWith(all + callback))
            && (handler.access & Opcodes.ACC_STATIC) == (target.access & Opcodes.ACC_STATIC);
    }

    // Whether everything the class uses from the given packages exists.
    private static boolean refsResolve(String className, String[] packages)
    {
        ClassNode node = node(className);
        if (node == null)
            return false;
        for (MethodNode m : node.methods)
            for (AbstractInsnNode insn : m.instructions)
            {
                if (insn instanceof FieldInsnNode f && ours(f.owner, packages) && !has(f.owner, f.name, f.desc, true, packages))
                    return miss(className, f.owner + "." + f.name);
                if (insn instanceof MethodInsnNode mi && ours(mi.owner, packages) && !has(mi.owner, mi.name, mi.desc, false, packages))
                    return miss(className, mi.owner + "." + mi.name + mi.desc);
                if (insn instanceof InvokeDynamicInsnNode indy)
                    for (Object arg : indy.bsmArgs)
                        if (arg instanceof Handle h && ours(h.getOwner(), packages)
                            && !has(h.getOwner(), h.getName(), h.getDesc(), h.getTag() <= 4, packages))
                            return miss(className, h.getOwner() + "." + h.getName());
            }
        return true;
    }

    private static boolean miss(String className, String what)
    {
        System.err.println("[Better Luck] " + className + " uses " + what + ", which is missing");
        return false;
    }

    @SafeVarargs
    private static AnnotationNode annotation(String desc, List<AnnotationNode>... lists)
    {
        for (List<AnnotationNode> list : lists)
            if (list != null)
                for (AnnotationNode a : list)
                    if (a.desc.equals(desc))
                        return a;
        return null;
    }

    private static boolean ours(String owner, String[] packages)
    {
        String name = owner.startsWith("[") ? owner.replaceAll("^\\[+L?|;$", "") : owner;
        for (String p : packages)
            if (name.startsWith(p))
                return true;
        return false;
    }

    // Looks the member up in the class, then its supertypes.
    private static boolean has(String owner, String name, String desc, boolean field, String[] packages)
    {
        if (owner.startsWith("[") || !ours(owner, packages))
            return true;
        ClassNode node = node(owner);
        if (node == null)
            return false;
        if (field ? node.fields.stream().anyMatch(f -> f.name.equals(name) && f.desc.equals(desc))
                  : node.methods.stream().anyMatch(m -> m.name.equals(name) && m.desc.equals(desc)))
            return true;
        List<String> supers = new ArrayList<>(node.interfaces);
        if (node.superName != null)
            supers.add(node.superName);
        for (String type : supers)
            if (ours(type, packages) ? has(type, name, desc, field, packages) : inherited(type, name, field))
                return true;
        return false;
    }

    // A member from a supertype outside the mod: Java types are checked, Minecraft and library types are trusted.
    private static boolean inherited(String type, String name, boolean field)
    {
        if (!type.startsWith("java/"))
            return true;
        try
        {
            for (Class<?> c = Class.forName(type.replace('/', '.'), false, ClassLoader.getPlatformClassLoader()); c != null; c = c.getSuperclass())
                if (field ? Arrays.stream(c.getDeclaredFields()).anyMatch(f -> f.getName().equals(name))
                          : Arrays.stream(c.getDeclaredMethods()).anyMatch(m -> m.getName().equals(name)))
                    return true;
            return false;
        }
        catch (Throwable e)
        {
            return true;
        }
    }

    private static ClassNode node(String internalName)
    {
        try
        {
            return MixinService.getService().getBytecodeProvider().getClassNode(internalName);
        }
        catch (Throwable e)
        {
            return null;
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
