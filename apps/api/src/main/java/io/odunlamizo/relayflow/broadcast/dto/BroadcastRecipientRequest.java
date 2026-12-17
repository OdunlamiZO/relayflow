package io.odunlamizo.relayflow.broadcast.dto;

// Docs: docs/codebase-components.md#broadcast-dto-records

import java.util.Map;
import java.util.UUID;

public record BroadcastRecipientRequest(
        UUID conversationId, UUID contactId, Map<String, String> variables) {}
