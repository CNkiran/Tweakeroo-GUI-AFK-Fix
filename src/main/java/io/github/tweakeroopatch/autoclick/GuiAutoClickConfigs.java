package io.github.tweakeroopatch.autoclick;

import com.google.common.collect.ImmutableList;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import fi.dy.masa.malilib.config.ConfigUtils;
import fi.dy.masa.malilib.config.IConfigBase;
import fi.dy.masa.malilib.config.IConfigHandler;
import fi.dy.masa.malilib.config.options.ConfigBoolean;
import fi.dy.masa.malilib.config.options.ConfigBooleanHotkeyed;
import fi.dy.masa.malilib.util.data.json.JsonUtils;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * malilib-backed config so the toggles are editable in the same config GUI that Tweakeroo uses.
 */
public final class GuiAutoClickConfigs implements IConfigHandler
{
    public static final GuiAutoClickConfigs INSTANCE = new GuiAutoClickConfigs();

    private static final String CONFIG_FILE = "tweakeroo_gui_autoclick.json";
    private static final String CATEGORY = "GuiAutoClick";

    // Master switch (also injected into Tweakeroo's config GUI).
    public static final ConfigBooleanHotkeyed ENABLED =
            new ConfigBooleanHotkeyed("guiAutoClickEnabled", true, "");

    public static final ConfigBoolean SKIP_TYPING_SCREENS =
            new ConfigBoolean("guiAutoClickSkipTypingScreens", true);

    public static final ConfigBoolean INCLUDE_CONTINUOUS_HOLD_TWEAKS =
            new ConfigBoolean("guiAutoClickIncludeContinuousHoldTweaks", false);

    private static final ImmutableList<IConfigBase> OPTIONS = ImmutableList.of(
            ENABLED,
            SKIP_TYPING_SCREENS,
            INCLUDE_CONTINUOUS_HOLD_TWEAKS
    );

    private GuiAutoClickConfigs()
    {
    }

    @Override
    public void load()
    {
        Path path = configPath();

        if (Files.exists(path))
        {
            JsonElement element = JsonUtils.parseJsonFile(path);

            if (element != null && element.isJsonObject())
            {
                ConfigUtils.readConfigBase(element.getAsJsonObject(), CATEGORY, OPTIONS);
            }
        }
    }

    @Override
    public void save()
    {
        Path path = configPath();

        try
        {
            Path parent = path.getParent();

            if (parent != null)
            {
                Files.createDirectories(parent);
            }

            JsonObject root = new JsonObject();
            ConfigUtils.writeConfigBase(root, CATEGORY, OPTIONS);
            JsonUtils.writeJsonToFile(root, path);
        }
        catch (Exception e)
        {
            TweakerooGuiAutoClick.LOGGER.warn("[{}] Failed to save config.", TweakerooGuiAutoClick.MOD_ID, e);
        }
    }

    private static Path configPath()
    {
        return FabricLoader.getInstance().getConfigDir().resolve(CONFIG_FILE);
    }
}
