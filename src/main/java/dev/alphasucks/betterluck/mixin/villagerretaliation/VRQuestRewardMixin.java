package dev.alphasucks.betterluck.mixin.villagerretaliation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import dev.alphasucks.betterluck.loot.QuestRewards;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.storage.loot.LootTable;

@Pseudo
@Mixin(targets = "com.jvn.villagerretaliation.quest.content.reward.QuestRewardResolver")
public abstract class VRQuestRewardMixin
{
    @Inject(method = "roll", at = @At("HEAD"), require = 0)
    private static void betterluck$begin(ServerLevel level, float luck, ResourceLocation id, RandomSource random,
        CallbackInfoReturnable<Object> cir)
    {
        QuestRewards.begin(level, id);
    }

    @ModifyExpressionValue(method = "roll", at = @At(value = "INVOKE",
        target = "Lcom/jvn/villagerretaliation/quest/content/reward/QuestRewardResolver$Resolution;table()Lnet/minecraft/world/level/storage/loot/LootTable;"),
        require = 0)
    private static LootTable betterluck$table(LootTable table)
    {
        QuestRewards.table(table);
        return table;
    }

    @Inject(method = "roll", at = @At("RETURN"), require = 0)
    private static void betterluck$end(ServerLevel level, float luck, ResourceLocation id, RandomSource random,
        CallbackInfoReturnable<Object> cir)
    {
        QuestRewards.end();
    }
}
