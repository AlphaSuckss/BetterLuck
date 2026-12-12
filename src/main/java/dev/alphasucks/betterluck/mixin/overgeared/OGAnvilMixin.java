package dev.alphasucks.betterluck.mixin.overgeared;

import java.util.UUID;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.compat.overgeared.OvergearedLuck;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.stirdrem.overgeared.ForgingQuality;
import net.stirdrem.overgeared.block.entity.AbstractSmithingAnvilBlockEntity;

@Mixin(AbstractSmithingAnvilBlockEntity.class)
public abstract class OGAnvilMixin
{
    @ModifyExpressionValue(method = "craftItem",
        at = @At(value = "INVOKE", target = "Lnet/stirdrem/overgeared/block/entity/AbstractSmithingAnvilBlockEntity;determineForgingQuality()Lnet/stirdrem/overgeared/ForgingQuality;"),
        require = 0)
    private ForgingQuality betterluck$luckyQuality(ForgingQuality quality)
    {
        if (!OvergearedLuck.on())
            return quality;
        AbstractSmithingAnvilBlockEntity self = (AbstractSmithingAnvilBlockEntity) (Object) this;
        Player player = self.getPlayer();
        Level level = self.getLevel();
        if (player == null && level != null)
        {
            UUID owner = self.getOwnerUUID();
            player = owner == null ? null : level.getPlayerByUUID(owner);
        }
        if (player == null || level == null)
            return quality;
        double chance = !BLConfig.OG_QUALITY_BUMP.get() ? 0 : LuckMath.signed(LuckMath.of(player), BLConfig.OG_QUALITY_BUMP_PER_LUCK, BLConfig.OG_QUALITY_BUMP_MAX);
        ForgingQuality result = OvergearedLuck.step(quality, chance, level.random);
        if (result != quality)
            LuckMath.debug("overgeared forge quality {} -> {} for {}", quality, result, player.getScoreboardName());
        return result;
    }
}
