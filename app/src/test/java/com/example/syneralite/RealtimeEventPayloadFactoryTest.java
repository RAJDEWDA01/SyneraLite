package com.example.syneralite;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.junit.Test;

public class RealtimeEventPayloadFactoryTest {

    @Test
    public void createTypingPayload_buildsExpectedJson() {
        String payload = RealtimeEventPayloadFactory.createTypingPayload(1L, 2L, true);
        JsonObject root = JsonParser.parseString(payload).getAsJsonObject();

        assertEquals(true, root.get("typing").getAsBoolean());
        assertEquals(1L, root.getAsJsonObject("sender").get("id").getAsLong());
        assertEquals(2L, root.getAsJsonObject("receiver").get("id").getAsLong());
    }

    @Test
    public void createReadReceiptPayload_buildsExpectedJson() {
        String payload = RealtimeEventPayloadFactory.createReadReceiptPayload(1L, 2L, 10L);
        JsonObject root = JsonParser.parseString(payload).getAsJsonObject();

        assertEquals(10L, root.get("messageId").getAsLong());
        assertEquals(1L, root.getAsJsonObject("reader").get("id").getAsLong());
        assertEquals(2L, root.getAsJsonObject("peer").get("id").getAsLong());
    }

    @Test
    public void createTypingPayload_throwsForInvalidIds() {
        assertThrows(IllegalArgumentException.class,
                () -> RealtimeEventPayloadFactory.createTypingPayload(0L, 2L, true));
        assertThrows(IllegalArgumentException.class,
                () -> RealtimeEventPayloadFactory.createTypingPayload(1L, -1L, true));
    }
}
