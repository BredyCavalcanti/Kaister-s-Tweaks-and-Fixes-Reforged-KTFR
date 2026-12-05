package br.kaister.kaisterstweaksandfixesreforged.compat.wings;

import net.minecraft.world.entity.player.Player;
import net.minecraftforge.fml.ModList;
import yesman.epicfight.api.client.forgeevent.UpdatePlayerMotionEvent;

import java.lang.reflect.Method;
import java.util.Optional;

/** Selects the custom flight motion without replacing Epic Fight actions. */
public final class WingsEpicFightMotionHandler {
    private WingsEpicFightMotionHandler() {
    }

    public static void onUpdatePlayerMotion(UpdatePlayerMotionEvent.BaseLayer event) {
        if (event.inaction() || !ModList.get().isLoaded("wings") || !event.getPlayerPatch().isEpicFightMode()) {
            return;
        }

        Player player = event.getPlayerPatch().getOriginal();
        if (isFlying(player)) {
            event.setMotion(WingsLivingMotions.WING);
        }
    }

    private static boolean isFlying(Player player) {
        try {
            ClassLoader loader = WingsEpicFightMotionHandler.class.getClassLoader();
            Class<?> flightsClass = Class.forName("me.paulf.wings.server.flight.Flights", true, loader);
            Class<?> flightType = Class.forName("me.paulf.wings.server.flight.Flight", true, loader);

            Method getFlight = null;
            for (Method method : flightsClass.getMethods()) {
                if (method.getName().equals("get")
                        && method.getParameterCount() == 1
                        && method.getParameterTypes()[0].isAssignableFrom(player.getClass())) {
                    getFlight = method;
                    break;
                }
            }
            if (getFlight == null) {
                return false;
            }

            Object result = getFlight.invoke(null, player);
            Object flight = result instanceof Optional<?> optional ? optional.orElse(null) : result;
            return flight != null
                    && Boolean.TRUE.equals(flightType.getMethod("isFlying").invoke(flight));
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return false;
        }
    }
}
