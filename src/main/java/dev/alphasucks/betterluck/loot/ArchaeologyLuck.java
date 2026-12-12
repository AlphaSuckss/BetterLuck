package dev.alphasucks.betterluck.loot;

import java.util.Objects;

import javax.annotation.Nullable;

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
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.Vec3;

public final class ArchaeologyLuck
{
    private ArchaeologyLuck() {}

    public static ItemStack roll(@Nullable Player player, LootTable table, LootParams params, ItemStack find)
    {
        if (player == null || !LuckMath.ready() || !BLConfig.ARCHAEOLOGY_ENABLED.get())
            return ItemStack.EMPTY;
        double chance = LuckMath.positive(LuckMath.of(player), BLConfig.ARCHAEOLOGY_PER_LUCK, BLConfig.ARCHAEOLOGY_MAX);
        if (chance <= 0 || player.getRandom().nextDouble() >= chance)
            return ItemStack.EMPTY;
        ObjectArrayList<ItemStack> items = table.getRandomItems(params);
        ItemStack bonus = items.isEmpty() ? ItemStack.EMPTY : items.getFirst();
        if (BLConfig.isBlacklisted(bonus.getItem()))
        {
            LuckMath.debug("archaeology bonus find for {} skipped: {} is blacklisted", player.getScoreboardName(), bonus);
            return ItemStack.EMPTY;
        }
        if (bonus.getMaxStackSize() == 1 && ItemStack.isSameItem(bonus, find))
        {
            LuckMath.debug("archaeology bonus find for {} skipped: a second {}", player.getScoreboardName(), bonus);
            return ItemStack.EMPTY;
        }
        if (!bonus.isEmpty())
            LuckMath.debug("archaeology bonus find for {}: {}", player.getScoreboardName(), bonus);
        return bonus;
    }

    public static void drop(Level level, BlockPos blockPos, @Nullable Direction face, ItemStack stack)
    {
        if (stack.isEmpty() || level.isClientSide())
            return;
        double width = EntityType.ITEM.getWidth();
        double inset = 1.0 - width;
        double half = width / 2.0;
        BlockPos pos = blockPos.relative(Objects.requireNonNullElse(face, Direction.UP), 1);
        ItemEntity entity = new ItemEntity(level,
            pos.getX() + 0.5 * inset + half,
            pos.getY() + 0.5 + EntityType.ITEM.getHeight() / 2.0F,
            pos.getZ() + 0.5 * inset + half,
            stack);
        entity.setDeltaMovement(Vec3.ZERO);
        level.addFreshEntity(entity);
    }
}
