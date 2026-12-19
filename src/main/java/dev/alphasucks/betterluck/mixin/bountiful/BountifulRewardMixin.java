package dev.alphasucks.betterluck.mixin.bountiful;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import io.ejekta.bountiful.bounty.types.builtin.BountyTypeItem;
import io.ejekta.bountiful.components.BountyDataEntry;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;

@Pseudo
@Mixin(targets = "io.ejekta.bountiful.bounty.types.builtin.BountyTypeItem")
public abstract class BountifulRewardMixin
{
    @ModifyExpressionValue(method = "giveReward",
        at = @At(value = "INVOKE", target = "Lio/ejekta/bountiful/components/BountyDataEntry;getAmount()I"), require = 0)
    private int betterluck$luckyReward(int amount, @Local(argsOnly = true) BountyDataEntry entry, @Local(argsOnly = true) Player player)
    {
        if (player == null || player.level().isClientSide || !LuckMath.ready() || !BLConfig.BOUNTIFUL_ENABLED.get())
            return amount;
        // One-of-a-kind rewards (tools, armour...) and blacklisted items are never doubled.
        Item item = BountyTypeItem.Companion.getItem(entry);
        if (item.getDefaultMaxStackSize() <= 1 || BLConfig.isBlacklisted(item))
            return amount;
        double share = LuckMath.positive(LuckMath.of(player), BLConfig.BOUNTIFUL_REWARD_PER_LUCK, BLConfig.BOUNTIFUL_REWARD_MAX);
        double extra = amount * share;
        // Random rounding, so small rewards still get the occasional extra item.
        int whole = (int) extra;
        if (player.getRandom().nextDouble() < extra - whole)
            whole++;
        if (whole > 0)
            LuckMath.debug("bounty reward {} -> {} for {}", amount, amount + whole, player.getScoreboardName());
        return amount + whole;
    }
}
