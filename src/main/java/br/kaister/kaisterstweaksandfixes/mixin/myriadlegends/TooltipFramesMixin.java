package br.kaister.kaisterstweaksandfixesreforged.mixin.myriadlegends;

import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Prevents Myriad Legends' TooltipFrames.drawDecor from starting a nested
 * tooltip background buffer while Equipment Compare renders its comparison
 * tooltip through Iceberg.
 *
 * The target class name is taken from the Myriad Legends stack trace. The
 * comparison tooltip remains enabled; only its decorative frame is skipped.
 * Ordinary Myriad Legends tooltips are untouched.
 */
@Pseudo
@Mixin(targets = "com.example.mymod.client.tooltipframe.TooltipFrames", remap = false)
public abstract class TooltipFramesMixin {

    @Inject(method = "drawDecor", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private static void ktfr$skipNestedComparisonFrame(CallbackInfo ci) {
        for (StackTraceElement element : Thread.currentThread().getStackTrace()) {
            if ("com.anthonyhilyard.equipmentcompare.gui.ComparisonTooltips"
                    .equals(element.getClassName())) {
                ci.cancel();
                return;
            }
        }
    }
}
