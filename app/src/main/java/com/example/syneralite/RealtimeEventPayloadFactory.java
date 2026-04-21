package com.example.syneralite;

import com.google.gson.Gson;
import com.google.gson.annotations.SerializedName;

public final class RealtimeEventPayloadFactory {

    private static final Gson GSON = new Gson();

    private RealtimeEventPayloadFactory() {
        // Utility class.
    }

    public static String createTypingPayload(long senderId, long receiverId, boolean isTyping) {
        validateIds(senderId, receiverId);
        TypingEvent payload = new TypingEvent(
                isTyping,
                new UserRef(senderId),
                new UserRef(receiverId)
        );
        return GSON.toJson(payload);
    }

    public static String createReadReceiptPayload(long readerId, long peerId, Long messageId) {
        validateIds(readerId, peerId);
        ReadReceiptEvent payload = new ReadReceiptEvent(
                messageId != null && messageId > 0 ? messageId : null,
                new UserRef(readerId),
                new UserRef(peerId)
        );
        return GSON.toJson(payload);
    }

    private static void validateIds(long senderId, long receiverId) {
        if (senderId <= 0 || receiverId <= 0) {
            throw new IllegalArgumentException("Sender/receiver IDs must be positive.");
        }
    }

    @SuppressWarnings("unused")
    private static final class TypingEvent {
        @SerializedName("typing")
        private final boolean typing;

        @SerializedName("sender")
        private final UserRef sender;

        @SerializedName("receiver")
        private final UserRef receiver;

        private TypingEvent(boolean typing, UserRef sender, UserRef receiver) {
            this.typing = typing;
            this.sender = sender;
            this.receiver = receiver;
        }
    }

    @SuppressWarnings("unused")
    private static final class ReadReceiptEvent {
        @SerializedName("messageId")
        private final Long messageId;

        @SerializedName("reader")
        private final UserRef reader;

        @SerializedName("peer")
        private final UserRef peer;

        private ReadReceiptEvent(Long messageId, UserRef reader, UserRef peer) {
            this.messageId = messageId;
            this.reader = reader;
            this.peer = peer;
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
