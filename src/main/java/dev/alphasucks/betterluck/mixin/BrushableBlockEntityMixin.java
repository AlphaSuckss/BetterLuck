package dev.alphasucks.betterluck.mixin;

import java.util.Objects;

import javax.annotation.Nullable;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.Vec3;

@Mixin(BrushableBlockEntity.class)
public abstract class BrushableBlockEntityMixin
{
    @Shadow
    @Nullable
    private Direction hitDirection;

    @Unique
    private ItemStack betterluck$bonusFind = ItemStack.EMPTY;

    @ModifyExpressionValue(method = "unpackLootTable", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/storage/loot/LootTable;getRandomItems(Lnet/minecraft/world/level/storage/loot/LootParams;J)Lit/unimi/dsi/fastutil/objects/ObjectArrayList;"))
    private ObjectArrayList<ItemStack> betterluck$rollBonusFind(ObjectArrayList<ItemStack> items, @Local LootTable table,
                                                               @Local LootParams params, @Local(argsOnly = true) Player player)
    {
        this.betterluck$bonusFind = ItemStack.EMPTY;
        if (!LuckMath.ready() || !BLConfig.ARCHAEOLOGY_ENABLED.get() || player == null)
            return items;
        double chance = LuckMath.positive(LuckMath.of(player), BLConfig.ARCHAEOLOGY_PER_LUCK, BLConfig.ARCHAEOLOGY_MAX);
        if (chance <= 0 || player.getRandom().nextDouble() >= chance)
            return items;
        // No fixed seed this time: the block's seed would just give the same find again.
        ObjectArrayList<ItemStack> bonus = table.getRandomItems(params);
        if (!bonus.isEmpty() && !bonus.getFirst().isEmpty())
        {
            this.betterluck$bonusFind = bonus.getFirst();
            LuckMath.debug("archaeology bonus find for {}: {}", player.getScoreboardName(), this.betterluck$bonusFind);
        }
        return items;
    }

    @Inject(method = "dropContent", at = @At("TAIL"))
    private void betterluck$dropBonusFind(Player player, CallbackInfo ci)
    {
        ItemStack bonus = this.betterluck$bonusFind;
        this.betterluck$bonusFind = ItemStack.EMPTY;
        BrushableBlockEntity self = (BrushableBlockEntity) (Object) this;
        Level level = self.getLevel();
        if (bonus.isEmpty() || level == null || level.isClientSide())
            return;
        double width = EntityType.ITEM.getWidth();
        double inset = 1.0 - width;
        double half = width / 2.0;
        BlockPos pos = self.getBlockPos().relative(Objects.requireNonNullElse(this.hitDirection, Direction.UP), 1);
        ItemEntity entity = new ItemEntity(level,
            pos.getX() + 0.5 * inset + half,
            pos.getY() + 0.5 + EntityType.ITEM.getHeight() / 2.0F,
            pos.getZ() + 0.5 * inset + half,
            bonus);
        entity.setDeltaMovement(Vec3.ZERO);
        level.addFreshEntity(entity);
    }
}
