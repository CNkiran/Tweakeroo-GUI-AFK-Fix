package io.github.cnkiran.tweakerooguiafkfix;

import fi.dy.masa.malilib.gui.GuiConfigsBase;
import fi.dy.masa.malilib.gui.GuiConfigsBase.ConfigOptionWrapper;

import java.util.ArrayList;
import java.util.List;

/**
 * The mod's own page in the config GUI. It is registered with
 * {@code Registry.CONFIG_SCREEN}, so it shows up in the config switcher dropdown of
 * Tweakeroo's (and other masa mods') config screen.
 *
 * <p>Its {@link #buildConfigList()} is also used by the dedicated tab button that is
 * added to Tweakeroo's own config screen.</p>
 */
public class AfkFixConfigGui extends GuiConfigsBase
{
    public AfkFixConfigGui()
    {
        super(10, 50, TweakerooAfkFix.MOD_ID, null,
                "Tweakeroo 后台挂机修复 / Tweakeroo GUI AFK Fix");
    }

    public static List<ConfigOptionWrapper> buildConfigList()
    {
        List<ConfigOptionWrapper> list = new ArrayList<>();

        list.add(new ConfigOptionWrapper("总开关 / Master"));
        list.add(new ConfigOptionWrapper(AfkFixConfigs.ENABLED));

        list.add(new ConfigOptionWrapper("周期性攻击 / 使用 / Periodic"));
        list.add(new ConfigOptionWrapper(AfkFixConfigs.PERIODIC_ATTACK));
        list.add(new ConfigOptionWrapper(AfkFixConfigs.PERIODIC_USE));

        list.add(new ConfigOptionWrapper("持续攻击 / 使用 / Hold"));
        list.add(new ConfigOptionWrapper(AfkFixConfigs.HOLD_ATTACK));
        list.add(new ConfigOptionWrapper(AfkFixConfigs.HOLD_USE));

        list.add(new ConfigOptionWrapper("其他 / Misc"));
        list.add(new ConfigOptionWrapper(AfkFixConfigs.SKIP_TYPING_SCREENS));

        return list;
    }

    @Override
    public List<ConfigOptionWrapper> getConfigs()
    {
        return buildConfigList();
    }
}
