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
@Mixin(targets = "io.github.manasmods.tensura.ability.skill.unique.GreatSageSkill")
public abstract class TensuraSkillCopyMixin
{
    @ModifyExpressionValue(method = "onPressed", at = {
        @At(value = "FIELD", target = "Lio/github/manasmods/tensura/config/ability/skill/UniqueSkillConfig$GreatSage;copyChance:F"),
        @At(value = "FIELD", target = "Lio/github/manasmods/tensura/config/ability/skill/UniqueSkillConfig$GreatSage;copyChanceMastered:F")},
        require = 0)
    private float betterluck$luckyCopy(float chance, @Local(argsOnly = true) LivingEntity user)
    {
        return (float) TensuraLuck.addPoints(chance, user, BLConfig.TENSURA_SKILLS, BLConfig.TENSURA_SKILL_PER_LUCK, BLConfig.TENSURA_SKILL_MAX,
            1, "Great Sage copy chance");
    }
}
