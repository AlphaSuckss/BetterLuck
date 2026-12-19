package dev.alphasucks.betterluck.mixin.thesift;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import dev.alphasucks.betterluck.loot.LuckLootModifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

// The Singer rolls its reward in code, so extra ones are rolled here with the bartering settings.
@Pseudo
@Mixin(targets = "mielon.thesift.entity.SingerBarter")
public abstract class SingerBarterMixin
{
    @WrapOperation(method = "reward", at = @At(value = "INVOKE",
        target = "Lmielon/thesift/entity/SingerBarter;rollReward(Lmielon/thesift/entity/SingerEntity;Lnet/minecraft/server/level/ServerLevel;)Lnet/minecraft/world/item/ItemStack;"),
        require = 0)
    private static ItemStack betterluck$luckyBarter(@Coerce Object singer, ServerLevel level, Operation<ItemStack> original,
        @Local(argsOnly = true) ServerPlayer player, @Local(argsOnly = true) Vec3 target)
    {
        ItemStack reward = original.call(singer, level);
        if (player == null || !LuckMath.ready() || !BLConfig.LOOT_ENABLED.get() || !BLConfig.BARTERING.enabled.get() || !BLConfig.SIFT_ENABLED.get())
            return reward;
        double luck = LuckMath.of(player) - BLConfig.LOOT_LUCK_OFFSET.get();
        if (luck <= 0)
            return reward;
        int extra = LuckLootModifier.extraRolls(luck, BLConfig.BARTERING.per.get(), BLConfig.BARTERING.roll.get(),
            BLConfig.BARTERING.chance.get().floatValue(), player.getRandom());
        Entity self = (Entity) singer;
        for (int i = 0; i < extra; i++)
        {
            ItemStack stack = original.call(singer, level);
            if (stack.isEmpty() || BLConfig.isBlacklisted(stack.getItem()))
                continue;
            LuckMath.debug("Singer barter for {}: extra {}", player.getScoreboardName(), stack);
            Vec3 toward = target.subtract(self.position()).multiply(1, 0, 1).normalize();
            ItemEntity item = new ItemEntity(level, self.getX() + toward.x * 0.6, self.getY() + 1.2, self.getZ() + toward.z * 0.6, stack);
            item.setDeltaMovement(toward.scale(0.3).add(0, 0.2, 0));
            item.setDefaultPickUpDelay();
            level.addFreshEntity(item);
        }
        return reward;
    }
}
