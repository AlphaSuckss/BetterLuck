package dev.alphasucks.betterluck.mixin.iceandfire;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

@Mixin(DragonBaseEntity.class)
public abstract class IafDragonHarvestMixin
{
    @WrapOperation(method = "mobInteract", at = @At(value = "INVOKE",
        target = "Lcom/iafenvoy/iceandfire/entity/DragonBaseEntity;getRandomDrop()Lnet/minecraft/world/item/ItemStack;"), require = 0)
    private ItemStack betterluck$luckyHarvest(DragonBaseEntity dragon, Operation<ItemStack> original, @Local(argsOnly = true) Player player)
    {
        ItemStack drop = original.call(dragon);
        if (player == null || dragon.level().isClientSide || !LuckMath.ready() || !BLConfig.IAF_ENABLED.get() || !BLConfig.IAF_DRAGON_HARVEST.get())
            return drop;
        double chance = LuckMath.positive(LuckMath.of(player), BLConfig.IAF_DRAGON_PER_LUCK, BLConfig.IAF_DRAGON_MAX);
        if (chance <= 0 || dragon.getRandom().nextDouble() >= chance)
            return drop;
        ItemStack extra = original.call(dragon);
        if (extra.isEmpty() || extra.getMaxStackSize() == 1 || BLConfig.isBlacklisted(extra.getItem()))
        {
            LuckMath.debug("dragon harvest for {}: second drop {} skipped", player.getScoreboardName(), extra);
            return drop;
        }
        dragon.spawnAtLocation(extra, 1.0F);
        LuckMath.debug("dragon harvest for {}: second drop {}", player.getScoreboardName(), extra);
        return drop;
    }
}
