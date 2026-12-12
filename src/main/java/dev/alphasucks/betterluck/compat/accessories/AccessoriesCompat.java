package dev.alphasucks.betterluck.compat.accessories;

import dev.alphasucks.betterluck.BetterLuck;
import dev.alphasucks.betterluck.config.BLConfig;
import io.wispforest.accessories.api.AccessoriesAPI;
import io.wispforest.accessories.api.Accessory;
import io.wispforest.accessories.api.attributes.AccessoryAttributeBuilder;
import io.wispforest.accessories.api.slot.SlotReference;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class AccessoriesCompat
{
    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(BetterLuck.MODID, "rabbit_foot_charm");

    private AccessoriesCompat() {}

    public static void init()
    {
        AccessoriesAPI.registerAccessory(Items.RABBIT_FOOT, new Accessory()
        {
            @Override
            public boolean canEquip(ItemStack stack, SlotReference slot)
            {
                return BLConfig.SPEC.isLoaded() && BLConfig.CHARM_ENABLED.get();
            }

            // A Rabbit's Foot has no use of its own, so right-clicking one would otherwise put it on.
            @Override
            public boolean canEquipFromUse(ItemStack stack)
            {
                return false;
            }

            @Override
            public void getDynamicModifiers(ItemStack stack, SlotReference slot, AccessoryAttributeBuilder builder)
            {
                if (BLConfig.SPEC.isLoaded() && BLConfig.CHARM_ENABLED.get())
                    builder.addExclusive(Attributes.LUCK, ID, BLConfig.CHARM_LUCK.get(), AttributeModifier.Operation.ADD_VALUE);
            }
        });
    }
}
