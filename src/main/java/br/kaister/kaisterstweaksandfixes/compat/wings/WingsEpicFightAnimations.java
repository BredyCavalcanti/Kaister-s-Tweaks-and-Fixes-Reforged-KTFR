package br.kaister.kaisterstweaksandfixesreforged.compat.wings;

import yesman.epicfight.api.animation.AnimationManager;
import yesman.epicfight.api.animation.AnimationManager.AnimationAccessor;
import yesman.epicfight.api.animation.types.StaticAnimation;
import yesman.epicfight.gameasset.Armatures;

/** Registers the custom animation used by the Forge Wings/Epic Fight bridge. */
public final class WingsEpicFightAnimations {
    public static AnimationAccessor<StaticAnimation> WING_FLIGHT;

    private WingsEpicFightAnimations() {
    }

    public static void register(AnimationManager.AnimationRegistryEvent event) {
        event.newBuilder("kaisterstweaksandfixesreforged", builder ->
                WING_FLIGHT = builder.nextAccessor(
                        "biped/living/wing",
                        accessor -> new StaticAnimation(true, accessor, Armatures.BIPED)
                )
        );
    }
}
