package br.kaister.kaisterstweaksandfixesreforged.mixin.neoforge.ftbqlang;

import br.kaister.kaisterstweaksandfixesreforged.neoforge.compat.FtbqLangCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Replaces FTBQLang's stale BaseScreen#draw injection on newer FTB Library.
 * FTB Library 2101.1.40 moved this Color4I.rgba call to drawModalPanels.
 */
@Pseudo
@Mixin(targets = "dev.ftb.mods.ftblibrary.ui.BaseScreen", remap = false)
public abstract class FtbqLangBaseScreenMixin {

    @ModifyArg(
            method = "drawModalPanels",
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/ftb/mods/ftblibrary/icon/Color4I;rgba(I)Ldev/ftb/mods/ftblibrary/icon/Color4I;",
                    remap = false
            ),
            index = 0,
            remap = false
    )
    private int ktfr$fadeLanguageBackdrop(int color) {
        return FtbqLangCompat.modalBackgroundColor(this, color);
    }
}
