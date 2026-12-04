package br.kaister.kaisterstweaksandfixesreforged.neoforge.compat;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

import java.io.InputStream;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Narrow compatibility bridge for FTBQLang 1.0.1 and the newer FTB Library
 * BaseScreen modal drawing API.
 *
 * FTBQLang is optional, so all links to its classes are reflective.
 */
public final class FtbqLangCompat {

    private static final String BASE_SCREEN_CLASS = "dev.ftb.mods.ftblibrary.ui.BaseScreen";
    private static final String LANGUAGE_CLIENT_CLASS = "dev.ftbqlang.client.QuestLanguageClient";
    private static final String FTBQLANG_MIXIN_CLASS = "dev/ftbqlang/mixin/client/BaseScreenMixin.class";
    private static final String MODIFY_ARG_DESC = "Lorg/spongepowered/asm/mixin/injection/ModifyArg;";

    private static volatile Method modalBackgroundColorMethod;
    private static volatile boolean lookupAttempted;
    private static volatile boolean replacementEnabled;

    private FtbqLangCompat() {
    }

    public static boolean isReplacementEnabled() {
        return replacementEnabled;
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
     * Checks the actual FTBQLang mixin bytecode instead of assuming every
     * version still contains the obsolete selector.
     */
    public static boolean hasLegacyBackdropTarget() {
        try (InputStream input = FtbqLangCompat.class.getClassLoader().getResourceAsStream(FTBQLANG_MIXIN_CLASS)) {
            if (input == null) {
                return false;
            }

            ClassNode mixinClass = new ClassNode();
            new ClassReader(input).accept(
                    mixinClass,
                    ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES
            );

            for (MethodNode method : mixinClass.methods) {
                if (!"ftbqlang$fadeLanguageBackdrop".equals(method.name)) {
                    continue;
                }
                if (usesLegacyDrawSelector(method.visibleAnnotations)
                        || usesLegacyDrawSelector(method.invisibleAnnotations)) {
                    return true;
                }
            }
        } catch (Exception | LinkageError ignored) {
            // Do not patch unknown FTBQLang bytecode.
        }
        return false;
    }

    private static boolean usesLegacyDrawSelector(List<AnnotationNode> annotations) {
        if (annotations == null) {
            return false;
        }

        for (AnnotationNode annotation : annotations) {
            if (!MODIFY_ARG_DESC.equals(annotation.desc) || annotation.values == null) {
                continue;
            }

            for (int i = 0; i + 1 < annotation.values.size(); i += 2) {
                if (!"method".equals(annotation.values.get(i))) {
                    continue;
                }

                Object selector = annotation.values.get(i + 1);
                if ("draw".equals(selector)) {
                    return true;
                }
                if (selector instanceof List<?> values && values.contains("draw")) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Enables KTFR's replacement and lets the narrowly scoped
     * IMixinErrorHandler discard only FTBQLang's obsolete BaseScreen mixin.
     * This must not mutate Mixin's private config internals: that happened too
     * late in the previous implementation and did not prevent the crash.
     */
    public static boolean prepareReplacement() {
        replacementEnabled = hasNewModalApi() && hasLegacyBackdropTarget();
        if (replacementEnabled) {
            System.getLogger("KTFR").log(
                    System.Logger.Level.INFO,
                    "Enabled FTBQLang compatibility: KTFR replaces the obsolete BaseScreen backdrop mixin on drawModalPanels."
            );
        }
        return replacementEnabled;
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
