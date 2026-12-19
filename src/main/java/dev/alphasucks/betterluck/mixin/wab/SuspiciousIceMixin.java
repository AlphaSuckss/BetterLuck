package dev.alphasucks.betterluck.mixin.wab;

import javax.annotation.Nullable;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import dev.alphasucks.betterluck.loot.ArchaeologyLuck;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;

// Suspicious ice is its own block entity with its own copy of the brushing code.
@Pseudo
@Mixin(targets = "net.wanmine.wab.block.entity.SuspiciousIceEntity")
public abstract class SuspiciousIceMixin
{
    @Shadow
    @Nullable
    private Direction hitDirection;

    @Unique
    private static final String BONUS_TAG = "betterluck:bonus_find";

    @Unique
    private ItemStack betterluck$bonusFind = ItemStack.EMPTY;

    @ModifyExpressionValue(method = "unpackLootTable", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/storage/loot/LootTable;getRandomItems(Lnet/minecraft/world/level/storage/loot/LootParams;J)Lit/unimi/dsi/fastutil/objects/ObjectArrayList;"), require = 0)
    private ObjectArrayList<ItemStack> betterluck$rollBonusFind(ObjectArrayList<ItemStack> items, @Local LootTable table,
                                                               @Local LootParams params, @Local(argsOnly = true) Player player)
    {
        if (!LuckMath.ready() || !BLConfig.WAB_ENABLED.get())
            return items;
        this.betterluck$bonusFind = ArchaeologyLuck.roll(player, table, params, items.isEmpty() ? ItemStack.EMPTY : items.getFirst());
        return items;
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"), require = 0)
    private void betterluck$saveBonusFind(CompoundTag tag, HolderLookup.Provider registries, CallbackInfo ci)
    {
        if (!this.betterluck$bonusFind.isEmpty())
            tag.put(BONUS_TAG, this.betterluck$bonusFind.save(registries));
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"), require = 0)
    private void betterluck$loadBonusFind(CompoundTag tag, HolderLookup.Provider registries, CallbackInfo ci)
    {
        this.betterluck$bonusFind = tag.contains(BONUS_TAG, Tag.TAG_COMPOUND)
            ? ItemStack.parseOptional(registries, tag.getCompound(BONUS_TAG))
            : ItemStack.EMPTY;
    }

    @Inject(method = "dropContent", at = @At("TAIL"), require = 0)
    private void betterluck$dropBonusFind(Player player, CallbackInfo ci)
    {
        ItemStack bonus = this.betterluck$bonusFind;
        this.betterluck$bonusFind = ItemStack.EMPTY;
        BlockEntity self = (BlockEntity) (Object) this;
        if (self.getLevel() != null)
            ArchaeologyLuck.drop(self.getLevel(), self.getBlockPos(), this.hitDirection, bonus);
    }
}
