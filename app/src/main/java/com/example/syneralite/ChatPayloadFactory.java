package com.example.syneralite;

import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;

public final class ChatPayloadFactory {

    private static final Gson GSON = new Gson();

    private ChatPayloadFactory() {
        // Utility class.
    }

    public static String create(long senderId, long receiverId, String content) {
        if (senderId <= 0 || receiverId <= 0) {
            throw new IllegalArgumentException("Sender/receiver IDs must be positive.");
        }

        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("Message content cannot be empty.");
        }

        OutboundMessage payload = new OutboundMessage(
                content,
                new UserRef(senderId),
                new UserRef(receiverId)
        );
        return GSON.toJson(payload);
    }

    @SuppressWarnings("unused")
    private static final class OutboundMessage {
        @SerializedName("content")
        private final String content;

        @SerializedName("sender")
        private final UserRef sender;

        @SerializedName("receiver")
        private final UserRef receiver;

        private OutboundMessage(String content, UserRef sender, UserRef receiver) {
            this.content = content;
            this.sender = sender;
            this.receiver = receiver;
        }
    }

    @SuppressWarnings("unused")
    private static final class UserRef {
        @SerializedName("id")
        private final long id;

        private UserRef(long id) {
            this.id = id;
        }
    }
}
