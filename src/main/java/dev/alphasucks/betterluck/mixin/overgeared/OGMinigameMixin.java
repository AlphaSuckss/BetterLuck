package dev.alphasucks.betterluck.mixin.overgeared;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.alphasucks.betterluck.LuckMath;
import dev.alphasucks.betterluck.compat.overgeared.OvergearedLuck;
import dev.alphasucks.betterluck.config.BLConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.stirdrem.overgeared.event.AnvilMinigameEvents;

@Mixin(AnvilMinigameEvents.class)
public abstract class OGMinigameMixin
{
    @Inject(method = "setupForQuality", at = @At("TAIL"), require = 0)
    private static void betterluck$luckyZones(String quality, CallbackInfo ci)
    {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !OvergearedLuck.on())
            return;
        double luck = LuckMath.of(mc.player);
        int perfect = (int) Math.round(LuckMath.signed(luck, BLConfig.OG_PERFECT_ZONE_PER_LUCK, BLConfig.OG_PERFECT_ZONE_MAX));
        int good = (int) Math.round(LuckMath.signed(luck, BLConfig.OG_GOOD_ZONE_PER_LUCK, BLConfig.OG_GOOD_ZONE_MAX));
        if ((perfect == 0 && good == 0) || !BLConfig.OG_ZONES.get())
            return;

        int[] p = resize(AnvilMinigameEvents.perfectZoneStart, AnvilMinigameEvents.perfectZoneEnd, perfect, 2);
        AnvilMinigameEvents.perfectZoneStart = p[0];
        AnvilMinigameEvents.perfectZoneEnd = p[1];
        // The good zone always contains the perfect zone.
        int[] g = resize(AnvilMinigameEvents.goodZoneStart, AnvilMinigameEvents.goodZoneEnd, good, p[1] - p[0]);
        AnvilMinigameEvents.goodZoneStart = Math.min(g[0], p[0]);
        AnvilMinigameEvents.goodZoneEnd = Math.max(g[1], p[1]);
        LuckMath.debug("overgeared zones for luck {}: perfect {}-{}, good {}-{}", luck,
            AnvilMinigameEvents.perfectZoneStart, AnvilMinigameEvents.perfectZoneEnd,
            AnvilMinigameEvents.goodZoneStart, AnvilMinigameEvents.goodZoneEnd);
    }

    private static int[] resize(int start, int end, int by, int minWidth)
    {
        int width = Mth.clamp(end - start + by, Math.max(1, minWidth), 99);
        int centre = (start + end) / 2;
        int newStart = Mth.clamp(centre - width / 2, 1, 100 - width);
        return new int[] {newStart, newStart + width};
    }
}
