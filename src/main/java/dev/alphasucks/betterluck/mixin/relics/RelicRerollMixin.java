package dev.alphasucks.betterluck.mixin.relics;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import it.hurts.sskirillss.relics.items.relics.base.IRelicItem;
import it.hurts.sskirillss.relics.network.packets.leveling.PacketRelicTweak;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

@Mixin(PacketRelicTweak.class)
public abstract class RelicRerollMixin
{
    @WrapOperation(method = "lambda$handle$0", at = @At(value = "INVOKE",
        target = "Lit/hurts/sskirillss/relics/items/relics/base/IRelicItem;reroll(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;Ljava/lang/String;)Z"),
        require = 0)
    private boolean betterluck$luckyReroll(IRelicItem relic, Player player, ItemStack stack, String ability, Operation<Boolean> original)
    {
        if (player == null || player.level().isClientSide || !LuckMath.ready() || !BLConfig.RELICS_ENABLED.get())
            return original.call(relic, player, stack, ability);
        int bonus = (int) Math.round(LuckMath.signed(LuckMath.of(player), BLConfig.RELICS_LUCK_PER_LUCK, BLConfig.RELICS_LUCK_MAX));
        if (bonus == 0)
            return original.call(relic, player, stack, ability);

        int max = relic.getMaxLuck();
        int before = relic.getRelicLuck(stack);
        int applied = Math.clamp(before + bonus, 0, max) - before;
        int qualityBefore = relic.getAbilityQuality(stack, ability);
        relic.setRelicLuck(stack, before + applied);
        boolean rerolled = false;
        try
        {
            rerolled = original.call(relic, player, stack, ability);
            return rerolled;
        }
        finally
        {
            int after = relic.getRelicLuck(stack);
            int restored;
            if (!rerolled)
                restored = before;
            else if (after < max)
                restored = after - applied; // exactly the relic luck Relics added (or took) during the reroll
            else
            {
                // Relics' own increase may have been cut off at the max; work it out the way Relics does.
                int lost = qualityBefore - relic.getAbilityQuality(stack, ability);
                int pity = lost > 0 ? (int) Math.ceil(lost / 2.0) : 0;
                restored = Math.max(after - applied, before + pity);
            }
            relic.setRelicLuck(stack, Math.clamp(restored, 0, max));
            LuckMath.debug("relic reroll for {}: relic luck {} {}{} during the roll, {} after", player.getScoreboardName(), before, applied < 0 ? "" : "+", applied,
                Math.clamp(restored, 0, max));
        }
    }
}
