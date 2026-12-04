package br.kaister.kaisterstweaksandfixesreforged.mixin;

import br.kaister.kaisterstweaksandfixesreforged.neoforge.compat.FtbqLangCompat;
import org.spongepowered.asm.mixin.extensibility.IMixinConfig;
import org.spongepowered.asm.mixin.extensibility.IMixinErrorHandler;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Handles only the known FTBQLang 1.0.1 / FTB Library API mismatch.
 *
 * The original FTBQLang mixin is required and fails during preparation on
 * FTB Library versions which moved modal drawing to drawModalPanels. In that
 * exact case, KTFR applies the replacement mixin to the new method.
 */
public final class FtbqLangMixinErrorHandler implements IMixinErrorHandler {

    private static final String BROKEN_MIXIN = "dev.ftbqlang.mixin.client.BaseScreenMixin";
    private static final String OLD_TARGET_ERROR = "could not find any targets matching 'draw'";
    private static final String BASE_SCREEN = "dev/ftb/mods/ftblibrary/ui/BaseScreen";

    @Override
    public ErrorAction onPrepareError(IMixinConfig config, Throwable error, IMixinInfo mixin, ErrorAction action) {
        if (mixin == null || !BROKEN_MIXIN.equals(mixin.getClassName())) {
            return action;
        }

        String message = error == null ? null : error.getMessage();
        if (message == null || !message.contains(OLD_TARGET_ERROR) || !message.contains(BASE_SCREEN)) {
            return action;
        }

        if (!FtbqLangCompat.hasNewModalApi()) {
            return action;
        }

        System.getLogger("KTFR").log(
                System.Logger.Level.WARNING,
                "Skipping FTBQLang's obsolete BaseScreen#draw injection; KTFR replaces it on drawModalPanels."
        );
        return ErrorAction.WARN;
    }

    @Override
    public ErrorAction onApplyError(String targetClassName, Throwable error, IMixinInfo mixin, ErrorAction action) {
        return action;
    }
}
