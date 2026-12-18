package com.reveltechnologies.revel_lib.api;

public enum InteractionResult {
    SUCCESS,
    CONSUME,
    PASS,
    FAIL;

    public boolean consumesAction() {
        return this == SUCCESS || this == CONSUME;
    }
}
