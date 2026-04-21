package com.example.syneralite;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

public class RealtimeRouteResolverTest {

    @Test
    public void resolvePath_usesFirstConfiguredRoute() {
        String resolved = RealtimeRouteResolver.resolvePath(
                " /app/chat-v2 ; /app/chat-v1 ",
                "/app/chat"
        );

        assertEquals("/app/chat-v2", resolved);
    }

    @Test
    public void resolvePath_fallsBackWhenConfiguredEmpty() {
        String resolved = RealtimeRouteResolver.resolvePath("   ", "app/chat");

        assertEquals("/app/chat", resolved);
    }

    @Test
    public void resolveUserScopedRoutes_supportsPrefixPlaceholderAndDeduplication() {
        List<String> routes = RealtimeRouteResolver.resolveUserScopedRoutes(
                "/queue/messages/user/ , /topic/messages/{userId} , /topic/messages/{userId}",
                "/queue/messages/user/",
                7L
        );

        assertEquals(
                Arrays.asList("/queue/messages/user/7", "/topic/messages/7"),
                routes
        );
    }

    @Test
    public void resolveUserScopedRoutes_supportsPercentPlaceholder() {
        List<String> routes = RealtimeRouteResolver.resolveUserScopedRoutes(
                "/topic/messages/%d",
                "/queue/messages/user/",
                12L
        );

        assertEquals(Arrays.asList("/topic/messages/12"), routes);
    }

    @Test
    public void resolveUserScopedRoutes_usesFallbackPrefix() {
        List<String> routes = RealtimeRouteResolver.resolveUserScopedRoutes(
                "",
                "queue/messages/user/",
                9L
        );

        assertEquals(Arrays.asList("/queue/messages/user/9"), routes);
    }
}
