package com.example.syneralite;

import com.google.gson.annotations.SerializedName;

public class NetworkMessage {
    @SerializedName("content")
    private String content;

    @SerializedName("sender")
    private UserData sender;

    public String getContent() {
        return content;
    }

    public UserData getSender() {
        return sender;
    }

    // A tiny helper class to catch the nested JSON: "sender": {"id": 1}
    public static class UserData {
        @SerializedName("id")
        private Long id;

        public Long getId() {
            return id;
        }
    }
}
