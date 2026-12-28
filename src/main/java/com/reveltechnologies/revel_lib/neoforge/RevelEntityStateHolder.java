package com.reveltechnologies.revel_lib.neoforge;

public interface RevelEntityStateHolder {
    boolean revel$isStateChecked();

    void revel$setStateChecked(boolean checked);

    RevelEntityManager.EntityState revel$getState();

    void revel$setState(RevelEntityManager.EntityState state);
}
