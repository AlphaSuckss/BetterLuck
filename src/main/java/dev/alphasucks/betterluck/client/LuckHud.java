package dev.alphasucks.betterluck.client;

import dev.alphasucks.betterluck.BetterLuck;
import dev.alphasucks.betterluck.config.BLClientConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

public final class LuckHud
{
    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(BetterLuck.MODID, "luck");

    private static double cachedLuck = Double.NaN;
    private static Component cachedText;
    private static int cachedWidth;

    private LuckHud() {}

    public static void register(RegisterGuiLayersEvent event)
    {
        event.registerAbove(VanillaGuiLayers.HOTBAR, ID, LuckHud::render);
    }

    private static void render(GuiGraphics graphics, DeltaTracker delta)
    {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || !BLClientConfig.SPEC.isLoaded() || !BLClientConfig.HUD_ENABLED.get())
            return;
        double luck = mc.player.getLuck();
        if (Math.abs(luck) < 0.005 && BLClientConfig.HUD_HIDE_AT_ZERO.get())
            return;

        // The text only changes when luck does, so it's built once per change instead of every frame.
        if (luck != cachedLuck || cachedText == null)
        {
            String value = luck == Math.rint(luck) ? String.valueOf((long) luck) : String.format("%.2f", luck);
            ChatFormatting colour = luck > 0 ? ChatFormatting.GREEN : luck < 0 ? ChatFormatting.RED : ChatFormatting.GRAY;
            cachedText = Component.translatable("betterluck.hud.luck", Component.literal(luck > 0 ? "+" + value : value).withStyle(colour));
            cachedWidth = mc.font.width(cachedText);
            cachedLuck = luck;
        }
        Component text = cachedText;

        Font font = mc.font;
        int w = cachedWidth;
        int sw = graphics.guiWidth();
        int sh = graphics.guiHeight();
        int x;
        int y;
        switch (BLClientConfig.HUD_CORNER.get())
        {
            case TOP_LEFT -> { x = 4; y = 4; }
            case TOP_RIGHT -> { x = sw - w - 4; y = 4; }
            case BOTTOM_LEFT -> { x = 4; y = sh - font.lineHeight - 4; }
            case BOTTOM_RIGHT -> { x = sw - w - 4; y = sh - font.lineHeight - 4; }
            // Right of the hotbar, level with the bottom of it.
            default -> { x = sw / 2 + 91 + 8; y = sh - font.lineHeight - 4; }
        }
        graphics.drawString(font, text, x + BLClientConfig.HUD_X.get(), y + BLClientConfig.HUD_Y.get(), 0xFFFFFF, true);
    }
}
