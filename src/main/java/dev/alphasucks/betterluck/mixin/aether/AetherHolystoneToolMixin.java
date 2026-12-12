package dev.alphasucks.betterluck.mixin.aether;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.aetherteam.aether.event.hooks.AbilityHooks;
import com.aetherteam.aether.item.tools.abilities.HolystoneTool;

import dev.alphasucks.betterluck.compat.aether.AetherLuck;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(AbilityHooks.ToolHooks.class)
public abstract class AetherHolystoneToolMixin
{
    @Inject(method = "handleHolystoneToolAbility", at = @At(value = "INVOKE",
        target = "Lcom/aetherteam/aether/item/tools/abilities/HolystoneTool;dropAmbrosium(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/block/state/BlockState;)V",
        shift = At.Shift.AFTER), require = 0)
    private static void betterluck$luckyAmbrosium(Player player, Level level, BlockPos pos, ItemStack stack, BlockState state, CallbackInfo ci)
    {
        Player lucky = AetherLuck.player(player, BLConfig.AETHER_HOLYSTONE);
        if (lucky != null && stack.getItem() instanceof HolystoneTool tool
            && AetherLuck.anotherTry(lucky, BLConfig.AETHER_AMBROSIUM_PER_LUCK, BLConfig.AETHER_AMBROSIUM_MAX, "Holystone tool ambrosium"))
            tool.dropAmbrosium(player, level, pos, stack, state);
    }
}
