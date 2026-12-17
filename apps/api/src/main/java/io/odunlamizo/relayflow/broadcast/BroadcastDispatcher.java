package io.odunlamizo.relayflow.broadcast;

// Docs: docs/codebase-components.md#broadcastdispatcher

import static net.logstash.logback.argument.StructuredArguments.kv;

import io.odunlamizo.relayflow.broadcast.domain.Broadcast;
import io.odunlamizo.relayflow.broadcast.domain.BroadcastRecipient;
import io.odunlamizo.relayflow.broadcast.domain.BroadcastRecipientStatus;
import io.odunlamizo.relayflow.broadcast.repository.BroadcastRecipientRepository;
import io.odunlamizo.relayflow.broadcast.repository.BroadcastRepository;
import io.odunlamizo.relayflow.messaging.MessagingService;
import io.odunlamizo.relayflow.messaging.domain.MessageDirection;
import io.odunlamizo.relayflow.messaging.domain.MessageSenderType;
import io.odunlamizo.relayflow.messaging.dto.CreateMessageRequest;
import io.odunlamizo.relayflow.messaging.dto.MessageResponse;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class BroadcastDispatcher {

    static final int MESSAGES_PER_SECOND = 10;

    private static final int MAX_ERROR_LENGTH = 500;

    private static final Logger log = LoggerFactory.getLogger(BroadcastDispatcher.class);

    private final BroadcastRepository broadcastRepository;

    private final BroadcastRecipientRepository recipientRepository;

    private final MessagingService messagingService;

    public BroadcastDispatcher(
            BroadcastRepository broadcastRepository,
            BroadcastRecipientRepository recipientRepository,
            MessagingService messagingService) {
        this.broadcastRepository = broadcastRepository;
        this.recipientRepository = recipientRepository;
        this.messagingService = messagingService;
    }

    @Scheduled(fixedDelay = 1000)
    public void sendDue() {
        List<BroadcastRecipient> recipients =
                recipientRepository.findNextPending(PageRequest.of(0, MESSAGES_PER_SECOND));

        if (recipients.isEmpty()) {
            return;
        }

        Map<UUID, UUID> workspaceIds =
                broadcastRepository
                        .findAllById(
                                recipients.stream()
                                        .map(BroadcastRecipient::getBroadcastId)
                                        .collect(Collectors.toSet()))
                        .stream()
                        .collect(Collectors.toMap(Broadcast::getId, Broadcast::getWorkspaceId));

        for (BroadcastRecipient recipient : recipients) {
            send(recipient, workspaceIds.get(recipient.getBroadcastId()));
        }

        int completedCount = broadcastRepository.completeFinished(Instant.now());

        if (completedCount > 0) {
            log.info("Broadcasts completed {}", kv("count", completedCount));
        }
    }

    void send(BroadcastRecipient recipient, UUID workspaceId) {
        try {
            MessageResponse message =
                    messagingService.createMessage(
                            workspaceId,
                            recipient.getConversationId(),
                            new CreateMessageRequest(
                                    MessageDirection.OUTBOUND,
                                    MessageSenderType.SYSTEM,
                                    recipient.getText(),
                                    null,
                                    Map.of("broadcastId", recipient.getBroadcastId().toString())),
                            null,
                            false);

            recipient.setStatus(BroadcastRecipientStatus.SENT);
            recipient.setMessageId(message.id());
            recipient.setSentAt(Instant.now());
        } catch (RuntimeException exception) {
            recipient.setStatus(BroadcastRecipientStatus.FAILED);
            recipient.setError(describe(exception));

            log.warn(
                    "Broadcast message failed {} {} {}",
                    kv("broadcastId", recipient.getBroadcastId()),
                    kv("conversationId", recipient.getConversationId()),
                    kv("reason", recipient.getError()));
        }

        recipientRepository.save(recipient);
    }

    private static String describe(RuntimeException exception) {
        String message = exception.getMessage();

        if (message == null || message.isBlank()) {
            return exception.getClass().getSimpleName();
        }

        return message.length() > MAX_ERROR_LENGTH
                ? message.substring(0, MAX_ERROR_LENGTH)
                : message;
    }
}
