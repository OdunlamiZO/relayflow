package io.odunlamizo.relayflow.broadcast.dto;

// Docs: docs/codebase-components.md#broadcast-dto-records

import io.odunlamizo.relayflow.broadcast.domain.BroadcastRecipientStatus;
import java.time.Instant;
import java.util.UUID;

public record BroadcastRecipientResponse(
        int position,
        UUID conversationId,
        UUID contactId,
        BroadcastRecipientStatus status,
        String error,
        UUID messageId,
        Instant sentAt) {}
