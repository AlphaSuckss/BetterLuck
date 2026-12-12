package dev.alphasucks.betterluck.mixin.lootr;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.loot.ArchaeologyLuck;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import noobanidus.mods.lootr.common.block.entity.LootrBrushableBlockEntity;

@Mixin(LootrBrushableBlockEntity.class)
public abstract class LootrBrushableMixin
{
    @ModifyExpressionValue(method = "dropContent", at = @At(value = "INVOKE",
        target = "Lnoobanidus/mods/lootr/common/block/entity/LootrBrushableBlockEntity;popItem(Lnet/minecraft/world/entity/player/Player;)Lnet/minecraft/world/item/ItemStack;"),
        require = 0)
    private ItemStack betterluck$bonusFind(ItemStack found, @Local(argsOnly = true) Player player)
    {
        LootrBrushableBlockEntity self = (LootrBrushableBlockEntity) (Object) this;
        if (found.isEmpty() || player == null || !(self.getLevel() instanceof ServerLevel level))
            return found;
        ResourceKey<LootTable> key = self.getInfoLootTable();
        if (key == null)
            return found;
        LootTable table = level.getServer().reloadableRegistries().getLootTable(key);
        LootParams params = new LootParams.Builder(level)
            .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(self.getBlockPos()))
            .withLuck(player.getLuck())
            .withParameter(LootContextParams.THIS_ENTITY, player)
            .create(LootContextParamSets.CHEST);
        ArchaeologyLuck.drop(level, self.getBlockPos(), self.getHitDirection(), ArchaeologyLuck.roll(player, table, params, found));
        return found;
    }
}
