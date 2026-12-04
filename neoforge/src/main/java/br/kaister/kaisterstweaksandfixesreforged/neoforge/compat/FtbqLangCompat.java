package br.kaister.kaisterstweaksandfixesreforged.neoforge.compat;

import java.lang.reflect.Method;

/**
 * Reflection bridge to FTBQLang so KTFR does not acquire a hard dependency on
 * the optional language-selection mod.
 */
public final class FtbqLangCompat {

    private static final String BASE_SCREEN_CLASS = "dev.ftb.mods.ftblibrary.ui.BaseScreen";
    private static final String LANGUAGE_CLIENT_CLASS = "dev.ftbqlang.client.QuestLanguageClient";

    private static volatile Method modalBackgroundColorMethod;
    private static volatile boolean lookupAttempted;

    private FtbqLangCompat() {
    }

    /**
     * Detects the FTB Library API generation that moved modal drawing out of
     * BaseScreen#draw and into BaseScreen#drawModalPanels.
     */
    public static boolean hasNewModalApi() {
        try {
            Class<?> baseScreen = Class.forName(
                    BASE_SCREEN_CLASS,
                    false,
                    FtbqLangCompat.class.getClassLoader()
            );
            for (Method method : baseScreen.getDeclaredMethods()) {
                if ("drawModalPanels".equals(method.getName()) && method.getParameterCount() == 2) {
                    return true;
                }
            }
        } catch (ClassNotFoundException | LinkageError | SecurityException ignored) {
            // The optional integration is simply unavailable.
        }
        return false;
    }

    /**
     * Delegates to the same color transformation used by FTBQLang 1.0.1.
     * If a future FTBQLang build changes that public bridge, preserve the
     * original color rather than crashing the rendering path.
     */
    public static int modalBackgroundColor(Object screen, int color) {
        Method method = getModalBackgroundColorMethod();
        if (method == null) {
            return color;
        }

        try {
            return (Integer) method.invoke(null, screen, color);
        } catch (ReflectiveOperationException | LinkageError | ClassCastException ignored) {
            return color;
        }
    }

    private static Method getModalBackgroundColorMethod() {
        if (!lookupAttempted) {
            synchronized (FtbqLangCompat.class) {
                if (!lookupAttempted) {
                    try {
                        Class<?> languageClient = Class.forName(
                                LANGUAGE_CLIENT_CLASS,
                                false,
                                FtbqLangCompat.class.getClassLoader()
                        );
                        modalBackgroundColorMethod = languageClient.getMethod(
                                "modalBackgroundColor",
                                Object.class,
                                int.class
                        );
                    } catch (ReflectiveOperationException | LinkageError | SecurityException ignored) {
                        // The optional bridge is unavailable; use the unmodified color.
                    } finally {
                        lookupAttempted = true;
                    }
                }
            }
        }
        return modalBackgroundColorMethod;
    }
}
