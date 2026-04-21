package com.example.syneralite;

public class Message {
    private final String content;
    private final boolean isSentByMe;
    private boolean seen;

    public Message(String content, boolean isSentByMe) {
        this(content, isSentByMe, false);
    }

    public Message(String content, boolean isSentByMe, boolean seen) {
        this.content = content;
        this.isSentByMe = isSentByMe;
        this.seen = seen;
    }

    public String getContent() {
        return content;
    }

    public boolean isSentByMe() {
        return isSentByMe;
    }

    public boolean isSeen() {
        return seen;
    }

    public void setSeen(boolean seen) {
        this.seen = seen;
    }
}
