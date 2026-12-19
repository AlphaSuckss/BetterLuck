package dev.alphasucks.betterluck.mixin.gateway;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.IntUnaryOperator;

import javax.annotation.Nullable;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import de.mrstilu2k6.gateway_of_doom.config.GatewayConfig.DifficultyConfig;
import de.mrstilu2k6.gateway_of_doom.config.GatewayConfig.DifficultyConfig.RewardSelection;
import de.mrstilu2k6.gateway_of_doom.entity.GatewayPortalEntity;
import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

// Luck only moves a reward within the chances and amounts the gateway's config sets, so nothing is ever copied.
@Mixin(GatewayPortalEntity.class)
public abstract class GatewayRewardMixin
{
    @Shadow
    private UUID ownerId;

    @Unique
    @Nullable
    private Player betterluck$owner()
    {
        MinecraftServer server = ((Entity) (Object) this).getServer();
        if (server == null || this.ownerId == null || !LuckMath.ready() || !BLConfig.GATEWAY_ENABLED.get())
            return null;
        return server.getPlayerList().getPlayer(this.ownerId);
    }

    @WrapOperation(method = "dropRewards", at = @At(value = "INVOKE",
        target = "Lde/mrstilu2k6/gateway_of_doom/diagnostic/GatewayTechnicalRules;chanceSucceeds(DD)Z"), require = 0)
    private boolean betterluck$luckyChance(double percent, double roll, Operation<Boolean> original)
    {
        double odds = percent >= 100 ? 1 : LuckMath.oddsFactor(this.betterluck$owner(), BLConfig.GATEWAY_REWARD_PER_LUCK, BLConfig.GATEWAY_REWARD_MAX);
        return original.call(Math.min(100, percent * odds), roll);
    }

    @WrapOperation(method = "dropRewards", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/RandomSource;nextInt(I)I"), require = 0)
    private int betterluck$luckyAmount(RandomSource random, int bound, Operation<Integer> original)
    {
        int roll = original.call(random, bound);
        double share = LuckMath.signed(LuckMath.of(this.betterluck$owner()), BLConfig.GATEWAY_REWARD_PER_LUCK, BLConfig.GATEWAY_REWARD_MAX);
        return roll + (int) Math.round(share >= 0 ? (bound - 1 - roll) * share : roll * share);
    }

    @WrapOperation(method = "dropRewards", at = @At(value = "INVOKE",
        target = "Lde/mrstilu2k6/gateway_of_doom/config/GatewayConfig$DifficultyConfig;selectRandomRewards(Ljava/util/function/IntUnaryOperator;)Ljava/util/List;"),
        require = 0)
    private List<RewardSelection> betterluck$luckyDraw(DifficultyConfig config, IntUnaryOperator random, Operation<List<RewardSelection>> original)
    {
        List<RewardSelection> drawn = original.call(config, random);
        Player owner = this.betterluck$owner();
        double chance = LuckMath.positive(LuckMath.of(owner), BLConfig.GATEWAY_REWARD_PER_LUCK, BLConfig.GATEWAY_REWARD_MAX);
        if (drawn.isEmpty() || drawn.size() > 100 || chance <= 0 || owner.getRandom().nextDouble() >= chance)
            return drawn;
        // Only something this gateway isn't already giving.
        for (RewardSelection extra : original.call(config, random))
            if (drawn.stream().noneMatch(d -> d.entry() == extra.entry()))
            {
                List<RewardSelection> more = new ArrayList<>(drawn);
                more.add(extra);
                LuckMath.debug("gateway for {}: one more reward", owner.getScoreboardName());
                return more;
            }
        return drawn;
    }
}
