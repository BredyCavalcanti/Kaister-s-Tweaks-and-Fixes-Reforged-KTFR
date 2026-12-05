package br.kaister.kaisterstweaksandfixesreforged.mixin;

import br.kaister.kaisterstweaksandfixesreforged.neoforge.compat.FtbqLangCompat;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.Mixins;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Set;

/**
 * Loader-neutral compatibility gate shared by the Forge and NeoForge payloads.
 *
 * Do not statically link either loader API here: this class is loaded by Mixin
 * before the loader-specific integrations are considered.
 */
public final class CompatibilityMixinPlugin implements IMixinConfigPlugin {

    private static final boolean NEOFORGE = isClassPresent("net.neoforged.fml.loading.LoadingModList");

    @Override
    public void onLoad(String mixinPackage) {
        // FTBQLang 1.0.1 still targets BaseScreen#draw. On newer FTB Library
        // versions that drawing call lives in drawModalPanels instead.
        // The registered IMixinErrorHandler skips only the obsolete
        // BaseScreen mixin; the rest of FTBQLang remains enabled.
        if (NEOFORGE && isModLoaded("ftbqlang") && isModLoaded("ftblibrary")
                && FtbqLangCompat.hasNewModalApi() && FtbqLangCompat.hasLegacyBackdropTarget()) {
            if (FtbqLangCompat.prepareReplacement()) {
                Mixins.registerErrorHandlerClass(
                        "br.kaister.kaisterstweaksandfixesreforged.mixin.FtbqLangMixinErrorHandler"
                );
            } else {
                System.getLogger("KTFR").log(
                        System.Logger.Level.WARNING,
                        "Could not safely enable the FTBQLang compatibility patch; leaving its mixin configuration untouched."
                );
            }
        }
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        // The original source-set mixins target Forge 1.20.1. They must never
        // be applied to the 1.21.1 runtime; its own port lives in .neoforge.
        boolean neoforgeMixin = mixinClassName.contains(".neoforge.");
        if (NEOFORGE != neoforgeMixin) {
            return false;
        }

        if (mixinClassName.contains(".ftbqlang.")) {
            return isModLoaded("ftbqlang") && isModLoaded("ftblibrary")
                    && FtbqLangCompat.isReplacementEnabled();
        }

        if (mixinClassName.contains(".sporesrp.")) {
            return isModLoaded("sporesrp");
        }

        if (mixinClassName.contains(".spore.")) {
            return isModLoaded("spore");
        }

        if (mixinClassName.contains(".nightfall.")) {
            return isModLoaded("efn") && isModLoaded("epicfight");
        }

        if (mixinClassName.contains(".epicfight.")) {
            return isModLoaded("epicfight");
        }

        if (mixinClassName.contains(".clienttweaks.")) {
            return isModLoaded("clienttweaks") && isModLoaded("balm");
        }

        if (mixinClassName.contains(".wings.")) {
            return isModLoaded("wings");
        }

        if (mixinClassName.contains(".simplybows.")) {
            return isModLoaded("simplybows");
        }

        if (mixinClassName.contains(".storagenetwork.")) {
            return isModLoaded("storagenetwork");
        }

        if (mixinClassName.contains(".curios.")) {
            return isModLoaded("curios");
        }

        if (mixinClassName.contains(".legendarytooltips.")) {
            return isModLoaded("legendarytooltips") && isModLoaded("relics");
        }

        if (mixinClassName.contains(".spelllib.")) {
            return isModLoaded("gtbcs_spell_lib");
        }

        return true;
    }

    private static boolean isClassPresent(String name) {
        try {
            Class.forName(name, false, CompatibilityMixinPlugin.class.getClassLoader());
            return true;
        } catch (ClassNotFoundException | LinkageError ignored) {
            return false;
        }
    }

    private static boolean isModLoaded(String modId) {
        try {
            String loadingListClassName = NEOFORGE
                    ? "net.neoforged.fml.loading.LoadingModList"
                    : "net.minecraftforge.fml.loading.LoadingModList";
            Class<?> loadingModListClass = Class.forName(loadingListClassName);
            Object loadingModList = loadingModListClass.getMethod("get").invoke(null);
            Method getModFileById = loadingModListClass.getMethod("getModFileById", String.class);
            return getModFileById.invoke(loadingModList, modId) != null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return false;
        }
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
