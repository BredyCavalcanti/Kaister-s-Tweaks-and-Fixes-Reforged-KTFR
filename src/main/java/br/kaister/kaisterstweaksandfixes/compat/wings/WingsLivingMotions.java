package br.kaister.kaisterstweaksandfixesreforged.compat.wings;

import yesman.epicfight.api.animation.LivingMotion;

/** Dedicated Epic Fight living motion used while Wings flight is active. */
public enum WingsLivingMotions implements LivingMotion {
    WING;

    private final int id;

    WingsLivingMotions() {
        this.id = LivingMotion.ENUM_MANAGER.assign(this);
    }

    @Override
    public int universalOrdinal() {
        return this.id;
    }
}
