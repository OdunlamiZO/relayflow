package io.odunlamizo.relayflow.broadcast.dto;

// Docs: docs/codebase-components.md#broadcast-dto-records

public record BroadcastCounts(long total, long pending, long sent, long failed, long skipped) {}
