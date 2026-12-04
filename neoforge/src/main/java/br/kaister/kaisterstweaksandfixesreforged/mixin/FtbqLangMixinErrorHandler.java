package br.kaister.kaisterstweaksandfixesreforged.mixin;

import br.kaister.kaisterstweaksandfixesreforged.neoforge.compat.FtbqLangCompat;
import org.spongepowered.asm.mixin.extensibility.IMixinConfig;
import org.spongepowered.asm.mixin.extensibility.IMixinErrorHandler;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Suppresses only FTBQLang 1.0.1's obsolete BaseScreen backdrop injection
 * when the newer FTB Library API is present.
 */
public final class FtbqLangMixinErrorHandler implements IMixinErrorHandler {

    private static final String FTBQLANG_CONFIG = "ftbqlang.mixins.json";
    private static final String FTBQLANG_MIXIN = "dev.ftbqlang.mixin.client.BaseScreenMixin";

    @Override
    public ErrorAction onPrepareError(IMixinConfig config, Throwable error, IMixinInfo mixin, ErrorAction action) {
        if (isObsoleteBackdropMixin(config, error, mixin)) {
            logSkippedMixin();
            return ErrorAction.WARN;
        }
        return action;
    }

    @Override
    public ErrorAction onApplyError(String targetClassName, Throwable error, IMixinInfo mixin, ErrorAction action) {
        // Missing injection points are reported during APPLY, not PREPARE.
        // The previous handler only covered PREPARE, so the fatal error was
        // allowed to propagate and prevented the title screen from opening.
        if (mixin != null && isObsoleteBackdropMixin(mixin.getConfig(), error, mixin)) {
            logSkippedMixin();
            return ErrorAction.WARN;
        }
        return action;
    }

    private static boolean isObsoleteBackdropMixin(IMixinConfig config, Throwable error, IMixinInfo mixin) {
        if (!FtbqLangCompat.isReplacementEnabled()
                || config == null || mixin == null
                || !FTBQLANG_CONFIG.equals(config.getName())
                || !FTBQLANG_MIXIN.equals(mixin.getClassName())) {
            return false;
        }

        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            String type = cause.getClass().getName();
            String message = cause.getMessage();
            if (type.endsWith("InvalidInjectionException")
                    && message != null
                    && message.contains("draw")) {
                return true;
            }
        }
        return false;
    }

    private static void logSkippedMixin() {
        System.getLogger("KTFR").log(
                System.Logger.Level.WARNING,
                "Skipping only FTBQLang's obsolete BaseScreen#draw backdrop mixin; KTFR supplies the drawModalPanels replacement."
        );
    }
}
