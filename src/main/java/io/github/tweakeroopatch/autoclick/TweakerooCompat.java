package io.github.tweakeroopatch.autoclick;

/**
 * Reflection-based access to Tweakeroo's config objects.
 *
 * <p>This intentionally avoids a compile-time dependency on Tweakeroo/malilib so the patch jar
 * doesn't need their (annotation-heavy) dev jars on the classpath and remains resilient to the
 * exact published artifact versions.</p>
 */
final class TweakerooCompat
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
            TweakerooGuiAutoClick.LOGGER.error("[{}] Tweakeroo classes were not found; the patch cannot run.",
                    TweakerooGuiAutoClick.MOD_ID, t);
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
}
