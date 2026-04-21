package com.example.syneralite;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class RealtimeRouteResolver {

    private RealtimeRouteResolver() {
        // Utility class.
    }

    public static String chatDestination() {
        return resolvePath(BuildConfig.STOMP_DESTINATION_CHAT, AppConstants.STOMP_DESTINATION_CHAT);
    }

    public static String typingDestination() {
        return resolvePath(BuildConfig.STOMP_DESTINATION_TYPING, AppConstants.STOMP_DESTINATION_TYPING);
    }

    public static String readReceiptDestination() {
        return resolvePath(
                BuildConfig.STOMP_DESTINATION_READ_RECEIPT,
                AppConstants.STOMP_DESTINATION_READ_RECEIPT
        );
    }

    public static List<String> messageTopicRoutes(long userId) {
        return resolveUserScopedRoutes(
                BuildConfig.STOMP_TOPIC_MESSAGES_PREFIXES,
                AppConstants.STOMP_TOPIC_MESSAGES_PREFIX,
                userId
        );
    }

    public static List<String> typingTopicRoutes(long userId) {
        return resolveUserScopedRoutes(
                BuildConfig.STOMP_TOPIC_TYPING_PREFIXES,
                AppConstants.STOMP_TOPIC_TYPING_PREFIX,
                userId
        );
    }

    public static List<String> readReceiptTopicRoutes(long userId) {
        return resolveUserScopedRoutes(
                BuildConfig.STOMP_TOPIC_READ_RECEIPT_PREFIXES,
                AppConstants.STOMP_TOPIC_READ_RECEIPT_PREFIX,
                userId
        );
    }

    static String resolvePath(String configuredPath, String fallbackPath) {
        List<String> candidates = parseCandidatePaths(configuredPath);
        if (!candidates.isEmpty()) {
            return candidates.get(0);
        }
        return normalizePath(fallbackPath);
    }

    static List<String> resolveUserScopedRoutes(
            String configuredPrefixes,
            String fallbackPrefix,
            long userId
    ) {
        List<String> prefixes = parseCandidatePaths(configuredPrefixes);
        if (prefixes.isEmpty()) {
            prefixes.add(normalizePath(fallbackPrefix));
        }

        Set<String> routes = new LinkedHashSet<>();
        for (String prefix : prefixes) {
            routes.add(applyUserId(prefix, userId));
        }
        return new ArrayList<>(routes);
    }

    private static List<String> parseCandidatePaths(String rawList) {
        List<String> result = new ArrayList<>();
        if (rawList == null) {
            return result;
        }
        String[] splitValues = rawList.split("[,;\\n\\r\\t ]+");
        Set<String> deduplicated = new LinkedHashSet<>();
        for (String candidate : splitValues) {
            String normalized = normalizePath(candidate);
            if (normalized != null && !normalized.isEmpty()) {
                deduplicated.add(normalized);
            }
        }
        result.addAll(deduplicated);
        return result;
    }

    private static String normalizePath(String path) {
        if (path == null) {
            return null;
        }
        String trimmed = path.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        if (!trimmed.startsWith("/")) {
            return "/" + trimmed;
        }
        return trimmed;
    }

    private static String applyUserId(String template, long userId) {
        if (template.contains("{userId}")) {
            return template.replace("{userId}", String.valueOf(userId));
        }
        if (template.contains("%d")) {
            return template.replace("%d", String.valueOf(userId));
        }
        if (template.endsWith("/")) {
            return template + userId;
        }
        return template + "/" + userId;
    }
}
