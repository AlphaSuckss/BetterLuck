package dev.alphasucks.betterluck.mixin.aether;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.aetherteam.aether.event.hooks.AbilityHooks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.compat.aether.AetherLuck;
import dev.alphasucks.betterluck.config.BLConfig;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;

@Mixin(AbilityHooks.ToolHooks.class)
public abstract class AetherGoldenAmberMixin
{
    @WrapOperation(method = "stripGoldenOak", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/storage/loot/LootTable;getRandomItems(Lnet/minecraft/world/level/storage/loot/LootParams;)Lit/unimi/dsi/fastutil/objects/ObjectArrayList;"),
        require = 0)
    private static ObjectArrayList<ItemStack> betterluck$luckyAmber(LootTable table, LootParams params, Operation<ObjectArrayList<ItemStack>> original,
        @Local(argsOnly = true) UseOnContext use)
    {
        ObjectArrayList<ItemStack> drops = original.call(table, params);
        Player player = AetherLuck.player(use.getPlayer(), BLConfig.AETHER_GOLDEN_AMBER);
        if (player != null && AetherLuck.anotherTry(player, BLConfig.AETHER_AMBER_PER_LUCK, BLConfig.AETHER_AMBER_MAX, "golden amber"))
            drops.addAll(original.call(table, params));
        return drops;
    }
}
