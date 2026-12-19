package dev.alphasucks.betterluck.mixin.recased;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import net.mint_gaming_studios.recased.helper.DynamicItemRegistry;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

// The reel is rolled in the game of the player opening the case, which then tells the server what it stopped on. Every
// item on the reel gets the same odds, so what rolls past is an honest picture of them.
@Pseudo
@Mixin(targets = "net.mint_gaming_studios.recased.menu.LootCaseMenu")
public abstract class RecasedReelMixin
{
    @Shadow @Final public Player player;
    @Shadow @Final private String lootCaseType;

    @WrapOperation(method = "scrollCenterSlots", at = @At(value = "INVOKE",
        target = "Lnet/mint_gaming_studios/recased/menu/LootCaseMenu;getRandomItemBasedOnRarity()Lnet/minecraft/world/item/ItemStack;"),
        require = 0)
    private ItemStack betterluck$luckyReel(@Coerce Object menu, Operation<ItemStack> original)
    {
        ItemStack first = original.call(menu);
        if (!LuckMath.ready() || !BLConfig.RECASED_ENABLED.get() || first.isEmpty())
            return first;
        double chance = LuckMath.signed(LuckMath.of(this.player), BLConfig.RECASED_PER_LUCK, BLConfig.RECASED_MAX);
        if (chance == 0 || this.player.getRandom().nextDouble() >= Math.abs(chance))
            return first;
        ItemStack second = original.call(menu);
        if (second.isEmpty())
            return first;
        int difference = betterluck$rank(second) - betterluck$rank(first);
        boolean swap = chance > 0 ? difference > 0 : difference < 0;
        if (swap)
            LuckMath.debug("case reel for {}: {} -> {}", this.player.getScoreboardName(), first, second);
        return swap ? second : first;
    }

    @Unique
    private int betterluck$rank(ItemStack stack)
    {
        String rarity = DynamicItemRegistry.determineRarity(stack, this.lootCaseType);
        return rarity == null ? 0 : switch (rarity)
        {
            case "legendary" -> 3;
            case "epic" -> 2;
            case "rare" -> 1;
            default -> 0;
        };
    }
}
