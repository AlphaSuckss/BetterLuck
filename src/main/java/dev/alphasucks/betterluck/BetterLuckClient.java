package dev.alphasucks.betterluck;

import dev.alphasucks.betterluck.client.LuckHud;
import dev.alphasucks.betterluck.config.BLClientConfig;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = BetterLuck.MODID, dist = Dist.CLIENT)
public final class BetterLuckClient
{
    public BetterLuckClient(IEventBus modBus, ModContainer container)
    {
        container.registerConfig(ModConfig.Type.CLIENT, BLClientConfig.SPEC);
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        modBus.addListener(LuckHud::register);
    }
}
