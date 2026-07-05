
package com.apriadisalim.backend.chat.system.model;

public class SystemMessage extends Message {
    private final String eventDetail;

    public SystemMessage(String eventDetail, String timestamp) {
        super("SYSTEM", timestamp);
        this.eventDetail = eventDetail;
    }

    @Override
    public String getFormattedMessage() {
        return "[" + getTimestamp() + "] *** " + eventDetail + " ***";
    }
}