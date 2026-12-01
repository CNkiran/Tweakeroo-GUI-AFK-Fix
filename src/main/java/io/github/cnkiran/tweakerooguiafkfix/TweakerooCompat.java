package io.github.cnkiran.tweakerooguiafkfix;

/**
 * Reflection-based access to Tweakeroo's config objects.
 *
 * <p>This intentionally avoids a compile-time dependency on Tweakeroo/malilib so the patch jar
 * doesn't need their (annotation-heavy) dev jars on the classpath and remains resilient to the
 * exact published artifact versions.</p>
 */
public final class TweakerooCompat
{
    private static final Class<?> FEATURE_TOGGLE;
    private static final Class<?> GENERIC_CONFIGS;

    static
    {
        Class<?> ft = null;
        Class<?> gc = null;

        try
        {
            ft = Class.forName("fi.dy.masa.tweakeroo.config.FeatureToggle");
            gc = Class.forName("fi.dy.masa.tweakeroo.config.Configs$Generic");
        }
        catch (Throwable t)
        {
            TweakerooAfkFix.LOGGER.error("[{}] Tweakeroo classes were not found; the patch cannot run.",
                    TweakerooAfkFix.MOD_ID, t);
        }

        FEATURE_TOGGLE = ft;
        GENERIC_CONFIGS = gc;
    }

    private TweakerooCompat()
    {
    }

    static boolean isToggleEnabled(String toggleName)
    {
        try
        {
            if (FEATURE_TOGGLE == null)
            {
                return false;
            }

            @SuppressWarnings({"unchecked", "rawtypes"})
            Object value = Enum.valueOf((Class) FEATURE_TOGGLE, toggleName);

            return (Boolean) FEATURE_TOGGLE.getMethod("getBooleanValue").invoke(value);
        }
        catch (Throwable t)
        {
            return false;
        }
    }

    static int getInt(String fieldName, int fallback)
    {
        try
        {
            if (GENERIC_CONFIGS == null)
            {
                return fallback;
            }

            Object config = GENERIC_CONFIGS.getField(fieldName).get(null);

            return (Integer) config.getClass().getMethod("getIntegerValue").invoke(config);
        }
        catch (Throwable t)
        {
            return fallback;
        }
    }

    // ---------------------------------------------------------------------
    // Tweakeroo's config GUI tab field (used by the dedicated tab button).
    // ---------------------------------------------------------------------

    private static java.lang.reflect.Field configTabField;

    private static java.lang.reflect.Field configTabField()
    {
        if (configTabField == null)
        {
            try
            {
                Class<?> guiConfigs = Class.forName("fi.dy.masa.tweakeroo.gui.GuiConfigs");
                configTabField = guiConfigs.getDeclaredField("tab");
                configTabField.setAccessible(true);
            }
            catch (Throwable t)
            {
                return null;
            }
        }

        return configTabField;
    }

    /**
     * @return Tweakeroo's current config GUI tab, or {@code null} when the mod's own tab is active.
     *         A non-null sentinel is returned when the field could not be resolved.
     */
    public static Object getTweakerooConfigTab()
    {
        try
        {
            java.lang.reflect.Field field = configTabField();
            return field != null ? field.get(null) : Boolean.FALSE;
        }
        catch (Throwable t)
        {
            return Boolean.FALSE;
        }
    }

    /**
     * Marks "none of Tweakeroo's own tabs is selected", which is used as the marker for
     * the mod's own tab being active.
     */
    public static void setTweakerooConfigTabNull()
    {
        try
        {
            java.lang.reflect.Field field = configTabField();

            if (field != null)
            {
                field.set(null, null);
            }
        }
        catch (Throwable ignored)
        {
        }
    }
}
