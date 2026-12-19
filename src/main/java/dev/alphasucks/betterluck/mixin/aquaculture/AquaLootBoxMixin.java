package dev.alphasucks.betterluck.mixin.aquaculture;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.loot.HandedLoot;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;

@Pseudo
@Mixin(targets = "com.teammetallurgy.aquaculture.item.LootBoxItem")
public abstract class AquaLootBoxMixin
{
    // The box only hands over the first item it rolls, so the extra ones are given to the player here.
    @WrapOperation(method = "use", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/storage/loot/LootTable;getRandomItems(Lnet/minecraft/world/level/storage/loot/LootParams;)Lit/unimi/dsi/fastutil/objects/ObjectArrayList;"),
        require = 0)
    private ObjectArrayList<ItemStack> betterluck$luckyBox(LootTable table, LootParams params, Operation<ObjectArrayList<ItemStack>> original,
        @Local(argsOnly = true) Player player)
    {
        HandedLoot.beginBox(player, params.getLevel(), true);
        ObjectArrayList<ItemStack> loot;
        List<ItemStack> extras;
        try
        {
            loot = original.call(table, params);
        }
        finally
        {
            extras = HandedLoot.end();
        }
        // An empty roll leaves the box unopened.
        if (!loot.isEmpty())
            for (ItemStack extra : extras)
                player.getInventory().placeItemBackInInventory(extra);
        return loot;
    }
}
