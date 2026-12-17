package io.odunlamizo.relayflow.broadcast;

// Docs: docs/codebase-components.md#backend-tests

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.odunlamizo.relayflow.broadcast.domain.Broadcast;
import io.odunlamizo.relayflow.broadcast.domain.BroadcastRecipient;
import io.odunlamizo.relayflow.broadcast.domain.BroadcastRecipientStatus;
import io.odunlamizo.relayflow.broadcast.repository.BroadcastRecipientRepository;
import io.odunlamizo.relayflow.broadcast.repository.BroadcastRepository;
import io.odunlamizo.relayflow.messaging.ConversationLockedException;
import io.odunlamizo.relayflow.messaging.MessagingService;
import io.odunlamizo.relayflow.messaging.domain.MessageDirection;
import io.odunlamizo.relayflow.messaging.domain.MessageSenderType;
import io.odunlamizo.relayflow.messaging.dto.CreateMessageRequest;
import io.odunlamizo.relayflow.messaging.dto.MessageResponse;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BroadcastDispatcherTest {

    private static final UUID WORKSPACE_ID = UUID.randomUUID();

    @Mock private BroadcastRepository broadcastRepository;

    @Mock private BroadcastRecipientRepository recipientRepository;

    @Mock private MessagingService messagingService;

    private BroadcastDispatcher dispatcher;

    @BeforeEach
    void setUp() {
        dispatcher =
                new BroadcastDispatcher(broadcastRepository, recipientRepository, messagingService);
    }

    @Test
    void aDeliveredMessageMarksTheRecipientSentAsASystemMessage() {
        BroadcastRecipient recipient = pendingRecipient();
        UUID messageId = UUID.randomUUID();
        MessageResponse message = messageResponse(messageId);
        when(messagingService.createMessage(
                        eq(WORKSPACE_ID),
                        eq(recipient.getConversationId()),
                        any(),
                        isNull(),
                        eq(false)))
                .thenReturn(message);

        dispatcher.send(recipient, WORKSPACE_ID);

        ArgumentCaptor<CreateMessageRequest> captor =
                ArgumentCaptor.forClass(CreateMessageRequest.class);
        verify(messagingService)
                .createMessage(any(), any(), captor.capture(), isNull(), anyBoolean());
        assertThat(captor.getValue().senderType()).isEqualTo(MessageSenderType.SYSTEM);
        assertThat(captor.getValue().text()).isEqualTo("Hi Ade");
        assertThat(recipient.getStatus()).isEqualTo(BroadcastRecipientStatus.SENT);
        assertThat(recipient.getMessageId()).isEqualTo(messageId);
        assertThat(recipient.getSentAt()).isNotNull();
        verify(recipientRepository).save(recipient);
    }

    @Test
    void aFailedDeliveryMarksTheRecipientFailedWithTheReason() {
        BroadcastRecipient recipient = pendingRecipient();
        when(messagingService.createMessage(any(), any(), any(), isNull(), anyBoolean()))
                .thenThrow(new ConversationLockedException("A workflow is handling it."));

        dispatcher.send(recipient, WORKSPACE_ID);

        assertThat(recipient.getStatus()).isEqualTo(BroadcastRecipientStatus.FAILED);
        assertThat(recipient.getError()).isEqualTo("A workflow is handling it.");
        verify(recipientRepository).save(recipient);
    }

    @Test
    void sendDueSendsTheNextBatchAndCompletesFinishedBroadcasts() {
        BroadcastRecipient recipient = pendingRecipient();
        Broadcast broadcast = new Broadcast();
        broadcast.setId(recipient.getBroadcastId());
        broadcast.setWorkspaceId(WORKSPACE_ID);
        when(recipientRepository.findNextPending(any())).thenReturn(List.of(recipient));
        when(broadcastRepository.findAllById(any())).thenReturn(List.of(broadcast));
        when(messagingService.createMessage(any(), any(), any(), isNull(), anyBoolean()))
                .thenReturn(messageResponse(UUID.randomUUID()));

        dispatcher.sendDue();

        verify(messagingService)
                .createMessage(eq(WORKSPACE_ID), any(), any(), isNull(), anyBoolean());
        verify(broadcastRepository).completeFinished(any());
    }

    @Test
    void sendDueDoesNothingWithoutPendingRecipients() {
        when(recipientRepository.findNextPending(any())).thenReturn(List.of());

        dispatcher.sendDue();

        verify(broadcastRepository, never()).completeFinished(any());
    }

    private static MessageResponse messageResponse(UUID messageId) {
        return new MessageResponse(
                messageId,
                WORKSPACE_ID,
                UUID.randomUUID(),
                MessageDirection.OUTBOUND,
                MessageSenderType.SYSTEM,
                "Hi Ade",
                null,
                Map.of(),
                Instant.now(),
                null);
    }

    private static BroadcastRecipient pendingRecipient() {
        BroadcastRecipient recipient = new BroadcastRecipient();
        recipient.setBroadcastId(UUID.randomUUID());
        recipient.setConversationId(UUID.randomUUID());
        recipient.setText("Hi Ade");
        recipient.setStatus(BroadcastRecipientStatus.PENDING);

        return recipient;
    }
}
