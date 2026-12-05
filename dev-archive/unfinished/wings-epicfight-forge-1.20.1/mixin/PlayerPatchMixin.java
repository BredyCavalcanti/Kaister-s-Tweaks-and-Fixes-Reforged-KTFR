package br.kaister.kaisterstweaksandfixesreforged.mixin.wings.epicfight;

import br.kaister.kaisterstweaksandfixesreforged.compat.wings.WingsEpicFightAnimations;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yesman.epicfight.api.animation.Animator;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;

/** Registers the dedicated wing-flight animation on Epic Fight's base animator. */
@Mixin(PlayerPatch.class)
public abstract class PlayerPatchMixin {
    @Inject(method = "initAnimator", at = @At("TAIL"), remap = false)
    private void ktfr$addWingFlightAnimation(Animator animator, CallbackInfo ci) {
        if (WingsEpicFightAnimations.WING_FLIGHT != null) {
            animator.addLivingAnimation(
                    br.kaister.kaisterstweaksandfixesreforged.compat.wings.WingsLivingMotions.WING,
                    WingsEpicFightAnimations.WING_FLIGHT
            );
        }
    }
}
