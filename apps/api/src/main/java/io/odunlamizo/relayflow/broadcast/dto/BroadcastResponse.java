package io.odunlamizo.relayflow.broadcast.dto;

// Docs: docs/codebase-components.md#broadcast-dto-records

import io.odunlamizo.relayflow.broadcast.domain.BroadcastStatus;
import java.time.Instant;
import java.util.UUID;

public record BroadcastResponse(
        UUID id,
        String reference,
        String message,
        BroadcastStatus status,
        BroadcastCounts counts,
        Instant createdAt,
        Instant completedAt) {}
