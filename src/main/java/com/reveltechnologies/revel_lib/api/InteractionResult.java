package com.reveltechnologies.revel_lib.api;

/**
 * Result of a block or item interaction.
 */
public enum InteractionResult {
    SUCCESS,
    CONSUME,
    PASS,
    FAIL;

    public boolean consumesAction() {
        return this == SUCCESS || this == CONSUME;
    }
}
