package dev.alphasucks.betterluck.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class BLClientConfig
{
    private static final String KEY = "betterluck.configuration.";

    public enum Corner
    {
        TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT, NEXT_TO_HOTBAR
    }

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue HUD_ENABLED;
    public static final ModConfigSpec.BooleanValue HUD_HIDE_AT_ZERO;
    public static final ModConfigSpec.EnumValue<Corner> HUD_CORNER;
    public static final ModConfigSpec.IntValue HUD_X;
    public static final ModConfigSpec.IntValue HUD_Y;

    static
    {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.comment("Shows your current luck on screen.").translation(KEY + "hud").push("hud");
        HUD_ENABLED = b.comment("Off by default: turn it on to see your luck on screen.").translation(KEY + "showLuck").define("showLuck", false);
        HUD_HIDE_AT_ZERO = b.comment("Hide it while your luck is 0.").translation(KEY + "hideAtZero").define("hideAtZero", true);
        HUD_CORNER = b.comment("Where on the screen it goes.").translation(KEY + "position").defineEnum("position", Corner.NEXT_TO_HOTBAR);
        HUD_X = b.comment("Move it right (or left, negative) by this many pixels.").translation(KEY + "offsetX").defineInRange("offsetX", 0, -1000, 1000);
        HUD_Y = b.comment("Move it down (or up, negative) by this many pixels.").translation(KEY + "offsetY").defineInRange("offsetY", 0, -1000, 1000);
        b.pop();
        SPEC = b.build();
    }

    private BLClientConfig() {}
}
