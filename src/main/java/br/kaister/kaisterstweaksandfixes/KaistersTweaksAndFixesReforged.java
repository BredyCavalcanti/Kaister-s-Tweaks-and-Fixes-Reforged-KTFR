package br.kaister.kaisterstweaksandfixesreforged;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(KaistersTweaksAndFixesReforged.MOD_ID)
public final class KaistersTweaksAndFixesReforged {
    public static final String MOD_ID = "kaisterstweaksandfixesreforged";

    public KaistersTweaksAndFixesReforged() {
        if (ModList.get().isLoaded("epicfight")) {
            IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
            try {
                Class<?> compat = Class.forName(
                        "br.kaister.kaisterstweaksandfixesreforged.compat.wings.WingsEpicFightBootstrap",
                        true,
                        getClass().getClassLoader()
                );
                compat.getMethod("register", IEventBus.class).invoke(null, modBus);
            } catch (ReflectiveOperationException | LinkageError ignored) {
                // Epic Fight is optional; an unavailable compatibility API must
                // never prevent KTFR from loading.
            }
        }
    }
}
