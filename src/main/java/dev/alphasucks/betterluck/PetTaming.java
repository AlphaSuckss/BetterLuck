package dev.alphasucks.betterluck;

import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class PetTaming
{
    private PetTaming() {}

    // A roll of 0 tames the pet.
    public static int roll(int roll, Entity pet, Player player)
    {
        if (player == null || player.level().isClientSide() || !LuckMath.ready())
            return roll;
        ModConfigSpec.BooleanValue on = BLConfig.TAMING.get(BuiltInRegistries.ENTITY_TYPE.getKey(pet.getType()).getNamespace());
        if (on == null || !on.get())
            return roll;
        return LuckMath.luckyZero(roll, player, BLConfig.TAMING_PER_LUCK, BLConfig.TAMING_MAX, pet.getRandom(), "taming");
    }
}
