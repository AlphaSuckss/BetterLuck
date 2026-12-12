package dev.alphasucks.betterluck.mixin.tensura;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Rarity;

@Pseudo
@Mixin(targets = "io.github.manasmods.tensura.enchantment.EngravingHelper")
public abstract class TensuraEngravingMixin
{
    @ModifyExpressionValue(method = "grantRandomEngraving", at = @At(value = "INVOKE",
        target = "Lio/github/manasmods/tensura/enchantment/EngravingHelper;getRarity(ILnet/minecraft/util/RandomSource;)Lnet/minecraft/world/item/Rarity;"),
        require = 0)
    private static Rarity betterluck$luckyRarity(Rarity rarity, @Local(argsOnly = true) LivingEntity holder)
    {
        if (!(holder instanceof Player player) || !on())
            return rarity;
        double chance = LuckMath.signed(LuckMath.of(player), BLConfig.TENSURA_ENGRAVING_PER_LUCK, BLConfig.TENSURA_ENGRAVING_MAX);
        if (chance == 0 || player.getRandom().nextDouble() >= Math.abs(chance))
            return rarity;
        Rarity changed = switch (rarity)
        {
            case COMMON -> chance > 0 ? Rarity.UNCOMMON : Rarity.COMMON;
            case UNCOMMON -> chance > 0 ? Rarity.RARE : Rarity.COMMON;
            case RARE -> chance > 0 ? Rarity.EPIC : Rarity.UNCOMMON;
            case EPIC -> chance > 0 ? Rarity.EPIC : Rarity.RARE;
        };
        if (changed == rarity)
            return rarity;
        LuckMath.debug("Tensura engraving rarity for {}: {} -> {}", player.getScoreboardName(), rarity, changed);
        return changed;
    }

    @ModifyExpressionValue(method = "grantRandomEngraving", at = @At(value = "FIELD",
        target = "Lio/github/manasmods/tensura/config/EnchantmentConfig;curseChance:D"), require = 0)
    private static double betterluck$luckyCurse(double curseChance, @Local(argsOnly = true) LivingEntity holder)
    {
        if (!(holder instanceof Player player) || !on())
            return curseChance;
        double share = LuckMath.signed(LuckMath.of(player), BLConfig.TENSURA_CURSE_PER_LUCK, BLConfig.TENSURA_CURSE_MAX);
        if (share == 0)
            return curseChance;
        double changed = Math.min(100, curseChance * (1 - share));
        LuckMath.debug("Tensura engraving curse chance for {}: {} -> {}", player.getScoreboardName(), curseChance, changed);
        return changed;
    }

    private static boolean on()
    {
        return LuckMath.ready() && BLConfig.TENSURA_ENABLED.get() && BLConfig.TENSURA_ENGRAVINGS.get();
    }
}
