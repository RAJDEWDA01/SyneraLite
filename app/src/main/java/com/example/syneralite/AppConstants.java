package com.example.syneralite;

public final class AppConstants {

    public static final String EXTRA_USER_ID = "USER_ID";
    public static final long PRIMARY_USER_ID = 1L;
    public static final long SECONDARY_USER_ID = 2L;
    public static final long TYPING_STOP_DELAY_MS = 1800L;

    public static final String STOMP_DESTINATION_CHAT = "/app/chat";
    public static final String STOMP_DESTINATION_TYPING = "/app/typing";
    public static final String STOMP_DESTINATION_READ_RECEIPT = "/app/read-receipt";

    public static final String STOMP_TOPIC_MESSAGES_PREFIX = "/queue/messages/user/";
    public static final String STOMP_TOPIC_TYPING_PREFIX = "/queue/typing/user/";
    public static final String STOMP_TOPIC_READ_RECEIPT_PREFIX = "/queue/read-receipts/user/";

    public static final int USERNAME_MIN_LENGTH = 3;
    public static final int USERNAME_MAX_LENGTH = 24;
    public static final int MESSAGE_MAX_LENGTH = 1000;

    private AppConstants() {
        // Prevent instantiation.
    }
}
