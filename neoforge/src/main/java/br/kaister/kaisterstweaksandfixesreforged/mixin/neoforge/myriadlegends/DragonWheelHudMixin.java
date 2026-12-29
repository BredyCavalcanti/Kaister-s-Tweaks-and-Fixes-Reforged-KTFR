package br.kaister.kaisterstweaksandfixesreforged.mixin.neoforge.myriadlegends;

import br.kaister.kaisterstweaksandfixesreforged.sorach.SorachTranslationState;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "com.example.mymod.dragontongue.client.DragonWheelHud")
public abstract class DragonWheelHudMixin {
    @Redirect(
            method = {"labels", "sentence"},
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/example/mymod/dragontongue/DragonWord;spoken()Ljava/lang/String;"
            ),
            require = 0
    )
    private static String ktfr$translateSorachWord(@Coerce Object word) {
        String original;
        String id;
        try {
            original = (String) word.getClass().getMethod("spoken").invoke(word);
            id = word.toString();
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return String.valueOf(word);
        }
        String language = Minecraft.getInstance().getLanguageManager().getSelected();
        return SorachTranslationState.translate(id, original, language);
    }
}
