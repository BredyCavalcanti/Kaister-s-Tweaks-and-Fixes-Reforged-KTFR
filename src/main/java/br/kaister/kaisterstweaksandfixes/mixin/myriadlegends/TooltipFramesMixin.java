package br.kaister.kaisterstweaksandfixesreforged.mixin.myriadlegends;

import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Prevents Myriad Legends' decorative tooltip frame from opening a second
 * BufferBuilder while Equipment Compare is rendering its nested comparison
 * tooltip through Iceberg.
 *
 * The comparison tooltip itself remains enabled; only its extra frame is
 * omitted. Ordinary Myriad Legends tooltips are untouched.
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
