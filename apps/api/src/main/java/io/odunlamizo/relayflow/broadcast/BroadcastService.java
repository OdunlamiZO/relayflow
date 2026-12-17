package io.odunlamizo.relayflow.broadcast;

// Docs: docs/codebase-components.md#broadcastservice

import static net.logstash.logback.argument.StructuredArguments.kv;

import io.odunlamizo.relayflow.broadcast.domain.Broadcast;
import io.odunlamizo.relayflow.broadcast.domain.BroadcastRecipient;
import io.odunlamizo.relayflow.broadcast.domain.BroadcastRecipientStatus;
import io.odunlamizo.relayflow.broadcast.domain.BroadcastStatus;
import io.odunlamizo.relayflow.broadcast.dto.BroadcastCounts;
import io.odunlamizo.relayflow.broadcast.dto.BroadcastRecipientRequest;
import io.odunlamizo.relayflow.broadcast.dto.BroadcastRecipientResponse;
import io.odunlamizo.relayflow.broadcast.dto.BroadcastResponse;
import io.odunlamizo.relayflow.broadcast.dto.CreateBroadcastRequest;
import io.odunlamizo.relayflow.broadcast.repository.BroadcastRecipientRepository;
import io.odunlamizo.relayflow.broadcast.repository.BroadcastRepository;
import io.odunlamizo.relayflow.common.ResourceNotFoundException;
import io.odunlamizo.relayflow.common.dto.PageResponse;
import io.odunlamizo.relayflow.messaging.domain.Conversation;
import io.odunlamizo.relayflow.messaging.repository.ConversationRepository;
import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.StringUtils;

@Service
public class BroadcastService {

    static final int MAX_MESSAGE_LENGTH = 4096;

    private static final int MAX_PAGE_SIZE = 100;

    private static final Pattern PLACEHOLDER =
            Pattern.compile("\\{\\{\\s*([A-Za-z][A-Za-z0-9_]*)\\s*}}");

    private static final Logger log = LoggerFactory.getLogger(BroadcastService.class);

    private final BroadcastRepository broadcastRepository;

    private final BroadcastRecipientRepository recipientRepository;

    private final ConversationRepository conversationRepository;

    private final TransactionTemplate transactionTemplate;

    public BroadcastService(
            BroadcastRepository broadcastRepository,
            BroadcastRecipientRepository recipientRepository,
            ConversationRepository conversationRepository,
            PlatformTransactionManager transactionManager) {
        this.broadcastRepository = broadcastRepository;
        this.recipientRepository = recipientRepository;
        this.conversationRepository = conversationRepository;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    public BroadcastResponse createBroadcast(UUID workspaceId, CreateBroadcastRequest request) {
        String reference =
                StringUtils.hasText(request.reference()) ? request.reference().trim() : null;

        try {
            return transactionTemplate.execute(status -> create(workspaceId, request, reference));
        } catch (DataIntegrityViolationException exception) {
            if (reference == null) {
                throw exception;
            }

            return transactionTemplate.execute(
                    status ->
                            broadcastRepository
                                    .findByReference(workspaceId, reference)
                                    .map(this::toResponse)
                                    .orElseThrow(() -> exception));
        }
    }

    @Transactional(readOnly = true)
    public BroadcastResponse getBroadcast(UUID workspaceId, UUID broadcastId) {
        return toResponse(findBroadcast(workspaceId, broadcastId));
    }

    @Transactional(readOnly = true)
    public PageResponse<BroadcastRecipientResponse> listRecipients(
            UUID workspaceId, UUID broadcastId, int page, int size) {
        Broadcast broadcast = findBroadcast(workspaceId, broadcastId);
        int pageSize = Math.clamp(size, 1, MAX_PAGE_SIZE);

        List<BroadcastRecipient> recipients =
                recipientRepository.findByBroadcast(
                        broadcast.getId(), PageRequest.of(Math.max(page, 0), pageSize + 1));
        boolean hasMore = recipients.size() > pageSize;

        List<BroadcastRecipientResponse> items =
                recipients.stream().limit(pageSize).map(this::toRecipientResponse).toList();

        return new PageResponse<>(items, hasMore, null);
    }

    static String render(String message, Map<String, String> variables, int position) {
        Map<String, String> values = variables == null ? Map.of() : variables;
        Matcher matcher = PLACEHOLDER.matcher(message);

        return matcher.replaceAll(
                match -> {
                    String name = match.group(1);
                    String value = values.get(name);

                    if (value == null) {
                        throw new IllegalArgumentException(
                                "Recipient " + position + " has no value for {{" + name + "}}.");
                    }

                    return Matcher.quoteReplacement(value);
                });
    }

    private BroadcastResponse create(
            UUID workspaceId, CreateBroadcastRequest request, String reference) {
        if (reference != null) {
            Optional<Broadcast> existing =
                    broadcastRepository.findByReference(workspaceId, reference);

            if (existing.isPresent()) {
                return toResponse(existing.get());
            }
        }

        Broadcast broadcast = new Broadcast();
        broadcast.setWorkspaceId(workspaceId);
        broadcast.setMessage(request.message());
        broadcast.setReference(reference);
        broadcast = broadcastRepository.saveAndFlush(broadcast);

        Set<UUID> conversationIds = new HashSet<>();
        List<BroadcastRecipient> recipients = new ArrayList<>();

        for (int index = 0; index < request.recipients().size(); index++) {
            recipients.add(
                    toRecipient(
                            workspaceId,
                            broadcast,
                            index,
                            request.recipients().get(index),
                            conversationIds));
        }

        recipientRepository.saveAll(recipients);

        boolean nothingToSend =
                recipients.stream()
                        .noneMatch(
                                recipient ->
                                        recipient.getStatus() == BroadcastRecipientStatus.PENDING);

        if (nothingToSend) {
            broadcast.setStatus(BroadcastStatus.COMPLETED);
            broadcast.setCompletedAt(Instant.now());
            broadcastRepository.save(broadcast);
        }

        log.info(
                "Broadcast created {} {} {}",
                kv("workspaceId", workspaceId),
                kv("broadcastId", broadcast.getId()),
                kv("recipientCount", recipients.size()));

        return toResponse(broadcast);
    }

    private BroadcastRecipient toRecipient(
            UUID workspaceId,
            Broadcast broadcast,
            int index,
            BroadcastRecipientRequest request,
            Set<UUID> conversationIds) {
        int position = index + 1;

        if ((request.conversationId() == null) == (request.contactId() == null)) {
            throw new IllegalArgumentException(
                    "Recipient " + position + " needs either a conversationId or a contactId.");
        }

        String text = render(broadcast.getMessage(), request.variables(), position);

        if (text.isBlank()) {
            throw new IllegalArgumentException(
                    "The message for recipient " + position + " is empty.");
        }

        if (text.length() > MAX_MESSAGE_LENGTH) {
            throw new IllegalArgumentException(
                    "The message for recipient "
                            + position
                            + " is longer than "
                            + MAX_MESSAGE_LENGTH
                            + " characters.");
        }

        BroadcastRecipient recipient = new BroadcastRecipient();
        recipient.setBroadcastId(broadcast.getId());
        recipient.setPosition(position);
        recipient.setContactId(request.contactId());
        recipient.setText(text);

        Optional<Conversation> conversation = findConversation(workspaceId, request);

        if (conversation.isEmpty()) {
            recipient.setConversationId(request.conversationId());
            recipient.setStatus(BroadcastRecipientStatus.SKIPPED);
            recipient.setError(
                    request.conversationId() != null
                            ? "Conversation not found"
                            : "Contact has no conversation");

            return recipient;
        }

        recipient.setConversationId(conversation.get().getId());
        recipient.setContactId(conversation.get().getContact().getId());

        if (!conversationIds.add(conversation.get().getId())) {
            recipient.setStatus(BroadcastRecipientStatus.SKIPPED);
            recipient.setError("Duplicate recipient");

            return recipient;
        }

        recipient.setStatus(BroadcastRecipientStatus.PENDING);

        return recipient;
    }

    private Optional<Conversation> findConversation(
            UUID workspaceId, BroadcastRecipientRequest request) {
        if (request.conversationId() != null) {
            return conversationRepository.findInWorkspace(request.conversationId(), workspaceId);
        }

        return conversationRepository
                .findByWorkspaceAndContact(workspaceId, request.contactId(), PageRequest.of(0, 1))
                .stream()
                .findFirst();
    }

    private Broadcast findBroadcast(UUID workspaceId, UUID broadcastId) {
        return broadcastRepository
                .findInWorkspace(broadcastId, workspaceId)
                .orElseThrow(() -> new ResourceNotFoundException("Broadcast not found"));
    }

    private BroadcastResponse toResponse(Broadcast broadcast) {
        Map<BroadcastRecipientStatus, Long> counts = new EnumMap<>(BroadcastRecipientStatus.class);

        for (Object[] row : recipientRepository.countByStatus(broadcast.getId())) {
            counts.put((BroadcastRecipientStatus) row[0], (Long) row[1]);
        }

        long pending = counts.getOrDefault(BroadcastRecipientStatus.PENDING, 0L);
        long sent = counts.getOrDefault(BroadcastRecipientStatus.SENT, 0L);
        long failed = counts.getOrDefault(BroadcastRecipientStatus.FAILED, 0L);
        long skipped = counts.getOrDefault(BroadcastRecipientStatus.SKIPPED, 0L);

        return new BroadcastResponse(
                broadcast.getId(),
                broadcast.getReference(),
                broadcast.getMessage(),
                broadcast.getStatus(),
                new BroadcastCounts(
                        pending + sent + failed + skipped, pending, sent, failed, skipped),
                broadcast.getCreatedAt(),
                broadcast.getCompletedAt());
    }

    private BroadcastRecipientResponse toRecipientResponse(BroadcastRecipient recipient) {
        return new BroadcastRecipientResponse(
                recipient.getPosition(),
                recipient.getConversationId(),
                recipient.getContactId(),
                recipient.getStatus(),
                recipient.getError(),
                recipient.getMessageId(),
                recipient.getSentAt());
    }
}
