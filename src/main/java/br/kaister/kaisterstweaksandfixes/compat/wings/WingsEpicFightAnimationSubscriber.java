package br.kaister.kaisterstweaksandfixesreforged.compat.wings;

import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import yesman.epicfight.api.animation.LivingMotion;
import yesman.epicfight.api.animation.AnimationManager;

/**
 * Epic Fight-only subscriber. It deliberately has no hard reference to Wings;
 * the optional Wings API is accessed reflectively by the client motion handler.
 */
@Mod.EventBusSubscriber(modid = "epicfight", bus = Mod.EventBusSubscriber.Bus.MOD)
public final class WingsEpicFightAnimationSubscriber {
    static {
        LivingMotion.ENUM_MANAGER.registerEnumCls(
                "kaisterstweaksandfixesreforged",
                WingsLivingMotions.class
        );
    }

    private WingsEpicFightAnimationSubscriber() {
    }

    @SubscribeEvent
    public static void onAnimationRegistry(AnimationManager.AnimationRegistryEvent event) {
        if (ModList.get().isLoaded("wings")) {
            WingsEpicFightAnimations.register(event);
        }
    }
}
