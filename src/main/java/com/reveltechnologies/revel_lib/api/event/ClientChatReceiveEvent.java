package com.reveltechnologies.revel_lib.api.event;

import java.util.Objects;

public final class ClientChatReceiveEvent extends CancellableEvent {
    private final String translationKey;
    private final String messageText;
    private final boolean overlay;

    public ClientChatReceiveEvent(String translationKey, String messageText, boolean overlay) {
        this.translationKey = translationKey == null ? "" : translationKey;
        this.messageText = Objects.requireNonNullElse(messageText, "");
        this.overlay = overlay;
    }

    public String translationKey() {
        return translationKey;
    }

    public String messageText() {
        return messageText;
    }

    public boolean overlay() {
        return overlay;
    }
}
