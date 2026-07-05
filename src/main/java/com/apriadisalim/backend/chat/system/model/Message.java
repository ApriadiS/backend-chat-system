
package com.apriadisalim.backend.chat.system.model;

public abstract class Message {
    private String sender;
    private String timestamp;

    public Message(String sender, String timestamp) {
        this.sender = sender;
        this.timestamp = timestamp;
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public abstract String getFormattedMessage();
}