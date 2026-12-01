package io.github.cnkiran.tweakerooguiafkfix;

import fi.dy.masa.malilib.config.ConfigManager;
import fi.dy.masa.malilib.registry.Registry;
import fi.dy.masa.malilib.util.data.ModInfo;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class TweakerooAfkFix implements ClientModInitializer
{
    public static final String MOD_ID = "tweakeroo-gui-afk-fix";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient()
    {
        ConfigManager.getInstance().registerConfigHandler(MOD_ID, AfkFixConfigs.INSTANCE);
        AfkFixConfigs.INSTANCE.load();

        // Dedicated config page. It shows up in the config switcher dropdown of
        // Tweakeroo's (and other masa mods') config screen.
        Registry.CONFIG_SCREEN.registerConfigScreenFactory(
                new ModInfo(MOD_ID, "Tweakeroo 后台挂机修复 / AFK Fix", AfkFixConfigGui::new));

        LOGGER.info("[{}] Loaded. Tweakeroo periodic/hold attack & use will keep working while a screen is open.", MOD_ID);
    }
}
