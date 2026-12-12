package dev.alphasucks.betterluck.mixin.tensura;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.compat.tensura.TensuraLuck;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.world.entity.LivingEntity;

@Pseudo
@Mixin(targets = "io.github.manasmods.tensura.ability.skill.unique.PrideSkill")
public abstract class TensuraPrideMixin
{
    @ModifyExpressionValue(method = {"copyOnDamage", "copyOnEffect"}, at = {
        @At(value = "FIELD", target = "Lio/github/manasmods/tensura/config/ability/skill/UniqueSkillConfig$Pride;copyChance:D"),
        @At(value = "FIELD", target = "Lio/github/manasmods/tensura/config/ability/skill/UniqueSkillConfig$Pride;copyChanceMastered:D")},
        require = 0)
    private double betterluck$luckyCopy(double chance, @Local(argsOnly = true, ordinal = 0) LivingEntity owner)
    {
        return TensuraLuck.addPoints(chance, owner, BLConfig.TENSURA_SKILLS, BLConfig.TENSURA_SKILL_PER_LUCK, BLConfig.TENSURA_SKILL_MAX,
            1, "Pride copy chance");
    }
}
