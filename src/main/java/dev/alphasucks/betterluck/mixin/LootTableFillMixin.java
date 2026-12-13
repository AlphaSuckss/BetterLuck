package dev.alphasucks.betterluck.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.alphasucks.betterluck.loot.ContainerFills;
import net.minecraft.world.Container;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;

@Mixin(LootTable.class)
public abstract class LootTableFillMixin
{
    @Inject(method = "fill", at = @At("HEAD"))
    private void betterluck$fillStart(Container container, LootParams params, long seed, CallbackInfo ci)
    {
        ContainerFills.begin((LootTable) (Object) this, container, params);
    }

    @Inject(method = "fill", at = @At("RETURN"))
    private void betterluck$fillEnd(Container container, LootParams params, long seed, CallbackInfo ci)
    {
        ContainerFills.end();
    }
}
