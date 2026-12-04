package br.kaister.kaisterstweaksandfixesreforged.neoforge.compat;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;
import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.Mixins;
import org.spongepowered.asm.mixin.extensibility.IMixinConfig;
import org.spongepowered.asm.mixin.transformer.Config;

import java.io.InputStream;
import java.lang.reflect.Field;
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
    private static final String FTBQLANG_CONFIG = "ftbqlang.mixins.json";
    private static final String FTBQLANG_PACKAGE = "dev.ftbqlang.mixin";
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
     * Before Mixin prepares the configs, make only FTBQLang's config optional.
     * That lets Mixin discard its one obsolete BaseScreen mixin without
     * aborting the other FTBQLang mixins or KTFR's replacement.
     */
    public static boolean prepareReplacement() {
        if (!hasNewModalApi() || !hasLegacyBackdropTarget()) {
            return false;
        }

        boolean patched = false;

        try {
            for (Config handle : Mixins.getConfigs()) {
                patched |= makeConfigOptional(handle.getConfig());
            }
        } catch (Throwable ignored) {
            // Continue with the active transformer's already-selected configs.
        }

        try {
            Object transformer = MixinEnvironment.getCurrentEnvironment().getActiveTransformer();
            if (transformer != null) {
                Object processor = readField(transformer, "processor");
                if (processor != null) {
                    patched |= patchConfigCollection(readField(processor, "pendingConfigs"));
                    patched |= patchConfigCollection(readField(processor, "configs"));
                }
            }
        } catch (Throwable ignored) {
            // The public pending-config collection may already have been enough.
        }

        replacementEnabled = patched;
        if (patched) {
            System.getLogger("KTFR").log(
                    System.Logger.Level.INFO,
                    "Enabled FTBQLang compatibility: the obsolete BaseScreen mixin is optional and KTFR replaces it on drawModalPanels."
            );
        }
        return patched;
    }

    private static boolean patchConfigCollection(Object configs) {
        if (!(configs instanceof Iterable<?> iterable)) {
            return false;
        }

        boolean patched = false;
        for (Object candidate : iterable) {
            if (candidate instanceof IMixinConfig config) {
                patched |= makeConfigOptional(config);
            }
        }
        return patched;
    }

    private static boolean makeConfigOptional(IMixinConfig config) {
        if (config == null
                || !FTBQLANG_CONFIG.equals(config.getName())
                || config.getMixinPackage() == null
                || !config.getMixinPackage().startsWith(FTBQLANG_PACKAGE)) {
            return false;
        }

        try {
            Field required = findField(config.getClass(), "required");
            if (!required.trySetAccessible()) {
                return false;
            }
            required.setBoolean(config, false);
            return true;
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return false;
        }
    }

    private static Object readField(Object instance, String fieldName) throws ReflectiveOperationException {
        if (instance == null) {
            return null;
        }
        Field field = findField(instance.getClass(), fieldName);
        if (!field.trySetAccessible()) {
            return null;
        }
        return field.get(instance);
    }

    private static Field findField(Class<?> type, String fieldName) throws NoSuchFieldException {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                return current.getDeclaredField(fieldName);
            } catch (NoSuchFieldException ignored) {
                // Continue through the hierarchy.
            }
        }
        throw new NoSuchFieldException(fieldName);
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
