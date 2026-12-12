package dev.alphasucks.betterluck.mixin.tensura;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import dev.alphasucks.betterluck.compat.tensura.TensuraLuck;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.world.entity.projectile.Projectile;

@Pseudo
@Mixin(targets = "io.github.manasmods.tensura.entity.magic.beam.PredatorMistProjectile")
public abstract class TensuraPredationMixin
{
    @ModifyExpressionValue(method = "devourTarget", at = @At(value = "FIELD",
        target = "Lio/github/manasmods/tensura/config/ability/skill/UniqueSkillConfig$Predator;predationSkillChance:F"), require = 0)
    private float betterluck$luckyPredation(float chance)
    {
        return (float) TensuraLuck.addPoints(chance, ((Projectile) (Object) this).getOwner(), BLConfig.TENSURA_SKILLS,
            BLConfig.TENSURA_SKILL_PER_LUCK, BLConfig.TENSURA_SKILL_MAX, 0.1, "predation skill chance");
    }
}
