package io.github.tweakeroopatch.autoclick;

import com.google.common.collect.ImmutableList;
import fi.dy.masa.malilib.config.ConfigManager;
import fi.dy.masa.malilib.config.IHotkeyTogglable;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class TweakerooGuiAutoClick implements ClientModInitializer
{
    public static final String MOD_ID = "tweakeroo_gui_autoclick";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient()
    {
        ConfigManager.getInstance().registerConfigHandler(MOD_ID, GuiAutoClickConfigs.INSTANCE);
        GuiAutoClickConfigs.INSTANCE.load();

        injectIntoConfigGui();

        LOGGER.info("[{}] Loaded. Tweakeroo periodic attack/use will keep working while a screen is open.", MOD_ID);
    }

    /**
     * Appends the master toggle to Tweakeroo's config GUI so it can be enabled/disabled in-game.
     * This is the hook Tweakeroo exposes for add-on mods (GuiConfigs#YEET_LIST is non-final).
     */
    private static void injectIntoConfigGui()
    {
        try
        {
            // Referenced reflectively so the patch still loads even if a different Tweakeroo build
            // renames this field.
            Class<?> guiConfigsClass = Class.forName("fi.dy.masa.tweakeroo.gui.GuiConfigs");

            @SuppressWarnings("unchecked")
            ImmutableList<IHotkeyTogglable> current =
                    (ImmutableList<IHotkeyTogglable>) guiConfigsClass.getField("YEET_LIST").get(null);

            ImmutableList<IHotkeyTogglable> updated = ImmutableList.<IHotkeyTogglable>builder()
                    .addAll(current)
                    .add(GuiAutoClickConfigs.ENABLED)
                    .build();

            guiConfigsClass.getField("YEET_LIST").set(null, updated);
        }
        catch (Throwable t)
        {
            LOGGER.warn("[{}] Could not inject the toggle into Tweakeroo's config GUI (field name changed?).", MOD_ID, t);
        }
    }
}
