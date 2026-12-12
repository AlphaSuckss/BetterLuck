package dev.alphasucks.betterluck.mixin;

import java.util.function.Consumer;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import dev.alphasucks.betterluck.loot.Rerolls;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.entries.LootItem;

@Mixin(LootItem.class)
public abstract class LootItemMixin
{
    @Shadow
    @Final
    private Holder<Item> item;

    @Inject(method = "createItemStack", at = @At("HEAD"), cancellable = true)
    private void betterluck$skipBlacklisted(Consumer<ItemStack> output, LootContext context, CallbackInfo ci)
    {
        if (Rerolls.active() && LuckMath.ready() && BLConfig.isBlacklisted(this.item.value()))
            ci.cancel();
    }
}
