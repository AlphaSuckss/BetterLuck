package dev.alphasucks.betterluck.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import dev.alphasucks.betterluck.PetTaming;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

// These pets are all tamed by one "1 in 3" style roll, the only nextInt in the method.
@Pseudo
@Mixin(targets = {
    "com.github.alexmodguy.alexscaves.server.entity.living.CandicornEntity",
    "com.github.alexmodguy.alexscaves.server.entity.living.RaycatEntity",
    "com.github.alexmodguy.alexscaves.server.entity.living.SubterranodonEntity",
    "com.github.alexmodguy.alexscaves.server.entity.living.TremorsaurusEntity",
    "com.jastkub.frozenfortress.entity.owl.WinterOwlEntity",
    "goblinstyranny.entity.GlitteronEntity",
    "mielon.thesift.entity.BlubEntity",
    "net.mcreator.arkanedomains.entity.ReanimatedEntity",
    "net.mcreator.mutateditems.entity.FireFoxEntity",
    "net.mcreator.sweetyarchaeology.entity.SpiderSpiritEntity",
    "net.mehvahdjukaar.courier_owls.bird.entity.TameableBird",
    "net.miauczel.legendary_monsters.entity.AnimatedMonster.Mobs.Pets.SkeloraptorEntity",
    "net.miauczel.legendary_monsters.entity.AnimatedMonster.Mobs.Pets.knights.FHauntedGuardEntity",
    "net.miauczel.legendary_monsters.entity.AnimatedMonster.Mobs.Pets.knights.FLivingArmorEntity",
    "net.vayns.echoesofhorizon.entity.AxolWhaleEntity",
    "net.vayns.echoesofhorizon.entity.DracopouikEntity",
    "net.vayns.echoesofhorizon.entity.RhoatEntity",
    "net.wanmine.wab.entity.Glider",
    "net.wanmine.wab.entity.Soarer",
    "the_great_outdoors.entity.NewtEntity"})
public abstract class PetTamingMixin
{
    @ModifyExpressionValue(method = {"mobInteract", "tryTame", "onFeedMixture"},
        at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(I)I"), require = 0)
    private int betterluck$luckyTaming(int roll, @Local(argsOnly = true) Player player)
    {
        return PetTaming.roll(roll, (Entity) (Object) this, player);
    }
}
