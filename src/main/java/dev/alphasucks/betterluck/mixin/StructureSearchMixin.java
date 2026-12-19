package dev.alphasucks.betterluck.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import dev.alphasucks.betterluck.loot.Rerolls;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.structure.Structure;

// A mod that adds a treasure map to loot searches the world for it, which is slow. Skip that on extra rolls that would drop the map anyway.
@Mixin(ServerLevel.class)
public abstract class StructureSearchMixin
{
    @Inject(method = "findNearestMapStructure", at = @At("HEAD"), cancellable = true)
    private void betterluck$skipWastedSearch(TagKey<Structure> tag, BlockPos pos, int radius, boolean skipKnown, CallbackInfoReturnable<BlockPos> cir)
    {
        if (Rerolls.active() && LuckMath.ready() && BLConfig.isBlacklisted(Items.FILLED_MAP))
            cir.setReturnValue(null);
    }
}
