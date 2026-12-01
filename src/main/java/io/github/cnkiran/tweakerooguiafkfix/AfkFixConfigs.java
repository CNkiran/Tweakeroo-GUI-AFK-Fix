package io.github.cnkiran.tweakerooguiafkfix;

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
 * malilib-backed config. All options are also shown on the mod's own page in the
 * config GUI (see {@link AfkFixConfigGui}).
 */
public final class AfkFixConfigs implements IConfigHandler
{
    public static final AfkFixConfigs INSTANCE = new AfkFixConfigs();

    private static final String CONFIG_FILE = TweakerooAfkFix.MOD_ID + ".json";
    private static final String CATEGORY = "AfkFix";

    // Master switch.
    public static final ConfigBooleanHotkeyed ENABLED =
            new ConfigBooleanHotkeyed("afkFixEnabled", true, "");

    // Periodic attack / use (includes Tweakeroo's "Periodic Hold" variants).
    public static final ConfigBoolean PERIODIC_ATTACK =
            new ConfigBoolean("afkFixPeriodicAttack", true,
                    "在打开界面时继续 Tweakeroo 的周期性攻击（左键）",
                    "周期性攻击 / Periodic Attack");

    public static final ConfigBoolean PERIODIC_USE =
            new ConfigBoolean("afkFixPeriodicUse", true,
                    "在打开界面时继续 Tweakeroo 的周期性使用（右键）",
                    "周期性使用 / Periodic Use");

    // Continuous attack / use (Tweakeroo "Hold Attack/Use").
    public static final ConfigBoolean HOLD_ATTACK =
            new ConfigBoolean("afkFixHoldAttack", true,
                    "在打开界面时继续 Tweakeroo 的持续攻击（长按左键）",
                    "持续攻击 / Hold Attack");

    public static final ConfigBoolean HOLD_USE =
            new ConfigBoolean("afkFixHoldUse", true,
                    "在打开界面时继续 Tweakeroo 的持续使用（长按右键）",
                    "持续使用 / Hold Use");

    public static final ConfigBoolean SKIP_TYPING_SCREENS =
            new ConfigBoolean("afkFixSkipTypingScreens", true,
                    "焦点在文本框（聊天/告示牌/书等）时暂停点击",
                    "打字时暂停 / Skip while typing");

    public static final ImmutableList<IConfigBase> OPTIONS = ImmutableList.of(
            ENABLED,
            PERIODIC_ATTACK,
            PERIODIC_USE,
            HOLD_ATTACK,
            HOLD_USE,
            SKIP_TYPING_SCREENS
    );

    private AfkFixConfigs()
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
            TweakerooAfkFix.LOGGER.warn("[{}] Failed to save config.", TweakerooAfkFix.MOD_ID, e);
        }
    }

    private static Path configPath()
    {
        return FabricLoader.getInstance().getConfigDir().resolve(CONFIG_FILE);
    }
}
