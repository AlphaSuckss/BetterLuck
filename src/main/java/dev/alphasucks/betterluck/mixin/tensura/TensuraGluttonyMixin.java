package dev.alphasucks.betterluck.mixin.tensura;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import dev.alphasucks.betterluck.compat.tensura.TensuraLuck;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.world.entity.projectile.Projectile;

@Pseudo
@Mixin(targets = "io.github.manasmods.tensura.entity.magic.beam.GluttonyMistProjectile")
public abstract class TensuraGluttonyMixin
{
    @ModifyExpressionValue(method = "devourTarget", at = @At(value = "FIELD",
        target = "Lio/github/manasmods/tensura/config/ability/skill/UniqueSkillConfig$Gluttony;predationSkillChance:F"), require = 0)
    private float betterluck$luckyPredation(float chance)
    {
        return (float) TensuraLuck.addPoints(chance, ((Projectile) (Object) this).getOwner(), BLConfig.TENSURA_SKILLS,
            BLConfig.TENSURA_SKILL_PER_LUCK, BLConfig.TENSURA_SKILL_MAX, 1, "gluttony skill chance");
    }
}
