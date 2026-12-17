package io.odunlamizo.relayflow.broadcast.domain;

// Docs: docs/codebase-components.md#broadcast

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "broadcast_recipients")
public class BroadcastRecipient {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "broadcast_id", nullable = false, updatable = false)
    private UUID broadcastId;

    @Column(name = "position", nullable = false, updatable = false)
    private int position;

    @Column(name = "conversation_id")
    private UUID conversationId;

    @Column(name = "contact_id")
    private UUID contactId;

    @Column(name = "text", columnDefinition = "text")
    private String text;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private BroadcastRecipientStatus status;

    @Column(name = "error", columnDefinition = "text")
    private String error;

    @Column(name = "message_id")
    private UUID messageId;

    @Column(name = "sent_at")
    private Instant sentAt;
}
