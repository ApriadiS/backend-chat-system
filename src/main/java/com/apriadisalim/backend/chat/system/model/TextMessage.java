
package com.apriadisalim.backend.chat.system.model;

public class TextMessage extends Message {
    private final String content;

    public TextMessage(String sender, String content, String timestamp) {
        super(sender, timestamp);
        this.content = content;
    }

    public TextMessage(String sender, String content) {
        super(sender, java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")));
        this.content = content;
    }

    public String getContent() {
        return content;
    }

    @Override
    public String getFormattedMessage() {
        return "[" + getTimestamp() + "] " + getSender() + ": " + content;
    }
}
