package io.odunlamizo.relayflow.broadcast.dto;

// Docs: docs/codebase-components.md#broadcast-dto-records

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record CreateBroadcastRequest(
        @NotBlank @Size(max = 4096) String message,
        @Size(max = 200) String reference,
        @NotEmpty @Size(max = 1000) List<@NotNull @Valid BroadcastRecipientRequest> recipients) {}
