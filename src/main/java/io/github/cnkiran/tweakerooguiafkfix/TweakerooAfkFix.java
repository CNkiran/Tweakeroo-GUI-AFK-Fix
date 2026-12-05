package io.github.cnkiran.tweakerooguiafkfix;

import fi.dy.masa.malilib.config.ConfigManager;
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

        LOGGER.info("[{}] Loaded. Tweakeroo periodic/hold attack & use will keep working while a screen is open.", MOD_ID);
    }
}
