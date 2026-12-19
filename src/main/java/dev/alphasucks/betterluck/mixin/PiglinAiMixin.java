package dev.alphasucks.betterluck.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.alphasucks.betterluck.loot.Bartering;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Player;

@Mixin(PiglinAi.class)
public abstract class PiglinAiMixin
{
    @Inject(method = "pickUpItem", at = @At("HEAD"))
    private static void betterluck$thrownGold(Piglin piglin, ItemEntity item, CallbackInfo ci)
    {
        // Any item, as other mods add their own barter currencies. Never while a barter is already running.
        if (!piglin.getBrain().hasMemoryValue(MemoryModuleType.ADMIRING_ITEM))
            Bartering.gaveGold(piglin, item.getOwner());
    }

    @Inject(method = "mobInteract", at = @At("RETURN"))
    private static void betterluck$handedGold(Piglin piglin, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir)
    {
        if (cir.getReturnValue().consumesAction())
            Bartering.gaveGold(piglin, player);
    }
}
