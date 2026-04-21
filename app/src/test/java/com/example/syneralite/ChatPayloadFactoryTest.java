package com.example.syneralite;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.junit.Test;

public class ChatPayloadFactoryTest {

    @Test
    public void create_buildsExpectedPayloadShape() {
        String payload = ChatPayloadFactory.create(1L, 2L, "hello");
        JsonObject root = JsonParser.parseString(payload).getAsJsonObject();

        assertEquals("hello", root.get("content").getAsString());
        assertEquals(1L, root.getAsJsonObject("sender").get("id").getAsLong());
        assertEquals(2L, root.getAsJsonObject("receiver").get("id").getAsLong());
    }

    @Test
    public void create_throwsForInvalidIds() {
        assertThrows(IllegalArgumentException.class, () -> ChatPayloadFactory.create(0L, 2L, "hello"));
        assertThrows(IllegalArgumentException.class, () -> ChatPayloadFactory.create(1L, -1L, "hello"));
    }

    @Test
    public void create_throwsForEmptyContent() {
        assertThrows(IllegalArgumentException.class, () -> ChatPayloadFactory.create(1L, 2L, ""));
        assertThrows(IllegalArgumentException.class, () -> ChatPayloadFactory.create(1L, 2L, " "));
    }
}
