package dev.alphasucks.betterluck.compat.curios;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;

import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

public final class CuriosCompat
{
    private CuriosCompat() {}

    public static void init()
    {
        CuriosApi.registerCurio(Items.RABBIT_FOOT, new ICurioItem()
        {
            @Override
            public boolean canEquip(SlotContext slot, ItemStack stack)
            {
                return BLConfig.SPEC.isLoaded() && BLConfig.CHARM_ENABLED.get();
            }

            @Override
            public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(SlotContext slot, ResourceLocation id, ItemStack stack)
            {
                if (!BLConfig.SPEC.isLoaded() || !BLConfig.CHARM_ENABLED.get())
                    return ImmutableMultimap.of();
                return ImmutableMultimap.of(Attributes.LUCK,
                    new AttributeModifier(id, BLConfig.CHARM_LUCK.get(), AttributeModifier.Operation.ADD_VALUE));
            }
        });
    }
}
