package br.kaister.kaisterstweaksandfixesreforged.mixin.clienttweaks;

import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Forge 1.20.1 counterpart to the NeoForge guard. Balm's active config map is
 * empty until its ModConfig.Loading event runs; Client Tweaks can be queried
 * before that event by other initialization code.
 */
@Pseudo
@Mixin(targets = "net.blay09.mods.clienttweaks.ClientTweaksConfig", remap = false)
public abstract class ClientTweaksConfigMixin {

    @Inject(method = "getActive", at = @At("HEAD"), cancellable = true, remap = false)
    private static void ktfr$guardUnloadedBalmConfig(CallbackInfoReturnable<Object> cir) {
        try {
            ClassLoader loader = ClientTweaksConfigMixin.class.getClassLoader();
            Class<?> configDataClass = Class.forName(
                    "net.blay09.mods.clienttweaks.ClientTweaksConfigData", true, loader);
            Class<?> balmClass = Class.forName("net.blay09.mods.balm.api.Balm", true, loader);
            Object balmConfig = balmClass.getMethod("getConfig").invoke(null);

            Class<?> reflectionClass = Class.forName(
                    "net.blay09.mods.balm.api.network.ConfigReflection", true, loader);
            Object identifier = reflectionClass.getMethod("getIdentifier", Class.class)
                    .invoke(null, configDataClass);

            Method getActiveConfig = balmConfig.getClass()
                    .getMethod("getActiveConfig", ResourceLocation.class);
            Object activeConfig = getActiveConfig.invoke(balmConfig, identifier);
            if (activeConfig == null) {
                cir.setReturnValue(configDataClass.getConstructor().newInstance());
            }
        } catch (InvocationTargetException exception) {
            if (exception.getCause() instanceof NullPointerException) {
                cir.setReturnValue(createDefaultConfig());
                return;
            }
            throw new IllegalStateException("Client Tweaks config lookup failed", exception.getCause());
        } catch (ReflectiveOperationException | LinkageError ignored) {
            // If an optional dependency changes its API, leave its own behavior in control.
        }
    }

    private static Object createDefaultConfig() {
        try {
            ClassLoader loader = ClientTweaksConfigMixin.class.getClassLoader();
            Class<?> configDataClass = Class.forName(
                    "net.blay09.mods.clienttweaks.ClientTweaksConfigData", true, loader);
            return configDataClass.getConstructor().newInstance();
        } catch (ReflectiveOperationException | LinkageError exception) {
            throw new IllegalStateException("Could not create default Client Tweaks config", exception);
        }
    }
}
