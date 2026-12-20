package com.reveltechnologies.revel_lib.api.event;

@FunctionalInterface
public interface EventSubscription {
    void unsubscribe();
}
