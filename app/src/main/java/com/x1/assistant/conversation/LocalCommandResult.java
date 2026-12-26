package com.x1.assistant.conversation;

public final class LocalCommandResult {
    private final boolean handled;
    private final String response;

    public LocalCommandResult(boolean handled, String response) {
        this.handled = handled;
        this.response = response;
    }

    public boolean isHandled() {
        return handled;
    }

    public String getResponse() {
        return response;
    }
}
