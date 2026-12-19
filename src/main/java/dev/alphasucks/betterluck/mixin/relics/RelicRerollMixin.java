package dev.alphasucks.betterluck.mixin.relics;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import it.hurts.sskirillss.relics.items.relics.base.IRelicItem;
import it.hurts.sskirillss.relics.network.packets.leveling.PacketRelicTweak;
import it.hurts.sskirillss.relics.utils.EntityUtils;
import net.minecraft.util.Mth;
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

        // A reroll the player can't pay for (or that isn't allowed) fails exactly as it would without Better Luck.
        if (!relic.mayPlayerReroll(player, stack, ability))
            return original.call(relic, player, stack, ability);

        int max = relic.getMaxLuck();
        int before = relic.getRelicLuck(stack);
        int realCost = relic.getRerollPlayerExperienceCost(stack, ability);
        int target = Math.clamp(before + bonus, 0, max);
        relic.setRelicLuck(stack, target);
        if (target > before)
        {
            // Relics checks the raised price; keep the boost within what the player can pay for right now.
            long total = EntityUtils.getPlayerTotalExperience(player);
            while (target > before && relic.getRerollPlayerExperienceCost(stack, ability) > total)
                relic.setRelicLuck(stack, --target);
        }
        int applied = target - before;
        int boostedCost = relic.getRerollPlayerExperienceCost(stack, ability);
        int qualityBefore = relic.getAbilityQuality(stack, ability);
        boolean rerolled = false;
        try
        {
            rerolled = original.call(relic, player, stack, ability);
            if (rerolled && boostedCost != realCost)
                betterluck$refund(player, boostedCost - realCost);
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

    // Gives back the difference the way vanilla adds experience, but without the XP-gain event: another mod that
    // multiplies or cancels XP gains must not turn the refund into free XP or a higher price.
    private static void betterluck$refund(Player player, int amount)
    {
        player.experienceProgress += (float) amount / player.getXpNeededForNextLevel();
        player.totalExperience = Mth.clamp(player.totalExperience + amount, 0, Integer.MAX_VALUE);
        while (player.experienceProgress < 0)
        {
            float points = player.experienceProgress * player.getXpNeededForNextLevel();
            boolean hadLevel = player.experienceLevel > 0;
            player.giveExperienceLevels(-1);
            player.experienceProgress = hadLevel ? 1 + points / player.getXpNeededForNextLevel() : 0;
        }
        while (player.experienceProgress >= 1)
        {
            player.experienceProgress = (player.experienceProgress - 1) * player.getXpNeededForNextLevel();
            player.giveExperienceLevels(1);
            player.experienceProgress /= player.getXpNeededForNextLevel();
        }
    }
}
