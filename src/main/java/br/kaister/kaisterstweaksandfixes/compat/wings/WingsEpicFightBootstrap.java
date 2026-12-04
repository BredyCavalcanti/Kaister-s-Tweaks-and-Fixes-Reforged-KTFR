package br.kaister.kaisterstweaksandfixesreforged.compat.wings;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.ModList;
import yesman.epicfight.api.animation.LivingMotion;

/**
 * Loaded reflectively only when Epic Fight is installed, keeping its API
 * optional for ordinary KTFR installations.
 */
public final class WingsEpicFightBootstrap {
    private WingsEpicFightBootstrap() {
    }

    public static void register(IEventBus modBus) {
        if (!ModList.get().isLoaded("wings")) {
            return;
        }

        LivingMotion.ENUM_MANAGER.registerEnumCls(
                "kaisterstweaksandfixesreforged",
                WingsLivingMotions.class
        );
        modBus.addListener(WingsEpicFightAnimations::register);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
                MinecraftForge.EVENT_BUS.addListener(
                        EventPriority.HIGH,
                        WingsEpicFightMotionHandler::onUpdatePlayerMotion
                )
        );
    }
}
