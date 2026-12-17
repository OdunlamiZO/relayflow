package io.odunlamizo.relayflow.broadcast;

// Docs: docs/codebase-components.md#backend-tests

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.odunlamizo.relayflow.broadcast.domain.Broadcast;
import io.odunlamizo.relayflow.broadcast.domain.BroadcastRecipient;
import io.odunlamizo.relayflow.broadcast.domain.BroadcastRecipientStatus;
import io.odunlamizo.relayflow.broadcast.domain.BroadcastStatus;
import io.odunlamizo.relayflow.broadcast.dto.BroadcastRecipientRequest;
import io.odunlamizo.relayflow.broadcast.dto.CreateBroadcastRequest;
import io.odunlamizo.relayflow.broadcast.repository.BroadcastRecipientRepository;
import io.odunlamizo.relayflow.broadcast.repository.BroadcastRepository;
import io.odunlamizo.relayflow.contact.domain.Contact;
import io.odunlamizo.relayflow.messaging.domain.Conversation;
import io.odunlamizo.relayflow.messaging.repository.ConversationRepository;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.PlatformTransactionManager;

@ExtendWith(MockitoExtension.class)
class BroadcastServiceTest {

    private static final UUID WORKSPACE_ID = UUID.randomUUID();

    @Mock private BroadcastRepository broadcastRepository;

    @Mock private BroadcastRecipientRepository recipientRepository;

    @Mock private ConversationRepository conversationRepository;

    @Mock private PlatformTransactionManager transactionManager;

    private BroadcastService service;

    @BeforeEach
    void setUp() {
        service =
                new BroadcastService(
                        broadcastRepository,
                        recipientRepository,
                        conversationRepository,
                        transactionManager);
    }

    @Test
    void renderFillsEachPlaceholderFromTheRecipientsVariables() {
        String text =
                BroadcastService.render(
                        "Hi {{firstName}}, your balance is {{ balance }}.",
                        Map.of("firstName", "Ade", "balance", "$5"),
                        1);

        assertThat(text).isEqualTo("Hi Ade, your balance is $5.");
    }

    @Test
    void renderRejectsAMissingVariable() {
        assertThatThrownBy(() -> BroadcastService.render("Hi {{firstName}}", Map.of(), 3))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Recipient 3 has no value for {{firstName}}.");
    }

    @Test
    void createQueuesKnownConversationsAndSkipsUnknownAndDuplicateOnes() {
        Conversation conversation = conversation();
        UUID unknownConversationId = UUID.randomUUID();
        UUID contactWithoutConversation = UUID.randomUUID();
        when(broadcastRepository.saveAndFlush(any()))
                .thenAnswer(invocation -> withId(invocation.getArgument(0)));
        when(conversationRepository.findInWorkspace(conversation.getId(), WORKSPACE_ID))
                .thenReturn(Optional.of(conversation));
        when(conversationRepository.findInWorkspace(unknownConversationId, WORKSPACE_ID))
                .thenReturn(Optional.empty());
        when(conversationRepository.findByWorkspaceAndContact(any(), any(), any()))
                .thenReturn(List.of());

        service.createBroadcast(
                WORKSPACE_ID,
                new CreateBroadcastRequest(
                        "Hi {{firstName}}",
                        null,
                        List.of(
                                new BroadcastRecipientRequest(
                                        conversation.getId(), null, Map.of("firstName", "Ade")),
                                new BroadcastRecipientRequest(
                                        unknownConversationId, null, Map.of("firstName", "Bola")),
                                new BroadcastRecipientRequest(
                                        null,
                                        contactWithoutConversation,
                                        Map.of("firstName", "Chi")),
                                new BroadcastRecipientRequest(
                                        conversation.getId(), null, Map.of("firstName", "Ade")))));

        List<BroadcastRecipient> recipients = savedRecipients();
        assertThat(recipients)
                .extracting(BroadcastRecipient::getStatus)
                .containsExactly(
                        BroadcastRecipientStatus.PENDING,
                        BroadcastRecipientStatus.SKIPPED,
                        BroadcastRecipientStatus.SKIPPED,
                        BroadcastRecipientStatus.SKIPPED);
        assertThat(recipients)
                .extracting(BroadcastRecipient::getError)
                .containsExactly(
                        null,
                        "Conversation not found",
                        "Contact has no conversation",
                        "Duplicate recipient");
        assertThat(recipients.get(0).getText()).isEqualTo("Hi Ade");
        assertThat(recipients.get(0).getContactId()).isEqualTo(conversation.getContact().getId());
    }

    @Test
    void createWithNothingToSendCompletesTheBroadcastStraightAway() {
        UUID unknownConversationId = UUID.randomUUID();
        when(broadcastRepository.saveAndFlush(any()))
                .thenAnswer(invocation -> withId(invocation.getArgument(0)));
        when(conversationRepository.findInWorkspace(unknownConversationId, WORKSPACE_ID))
                .thenReturn(Optional.empty());

        service.createBroadcast(
                WORKSPACE_ID,
                new CreateBroadcastRequest(
                        "Hello",
                        null,
                        List.of(new BroadcastRecipientRequest(unknownConversationId, null, null))));

        ArgumentCaptor<Broadcast> captor = ArgumentCaptor.forClass(Broadcast.class);
        verify(broadcastRepository).save(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(BroadcastStatus.COMPLETED);
        assertThat(captor.getValue().getCompletedAt()).isNotNull();
    }

    @Test
    void createWithAKnownReferenceReturnsTheExistingBroadcast() {
        Broadcast existing = withId(new Broadcast());
        existing.setReference("announcement-42");
        when(broadcastRepository.findByReference(WORKSPACE_ID, "announcement-42"))
                .thenReturn(Optional.of(existing));

        var response =
                service.createBroadcast(
                        WORKSPACE_ID,
                        new CreateBroadcastRequest(
                                "Hello",
                                "announcement-42",
                                List.of(
                                        new BroadcastRecipientRequest(
                                                UUID.randomUUID(), null, null))));

        assertThat(response.id()).isEqualTo(existing.getId());
        verify(broadcastRepository, never()).saveAndFlush(any());
        verify(recipientRepository, never()).saveAll(any());
    }

    @Test
    void aReferenceSavedByAConcurrentRequestReturnsThatBroadcast() {
        Broadcast existing = withId(new Broadcast());
        existing.setReference("announcement-42");
        when(broadcastRepository.findByReference(WORKSPACE_ID, "announcement-42"))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(existing));
        when(broadcastRepository.saveAndFlush(any()))
                .thenThrow(new DataIntegrityViolationException("uq_broadcast_reference"));

        var response =
                service.createBroadcast(
                        WORKSPACE_ID,
                        new CreateBroadcastRequest(
                                "Hello",
                                "announcement-42",
                                List.of(
                                        new BroadcastRecipientRequest(
                                                UUID.randomUUID(), null, null))));

        assertThat(response.id()).isEqualTo(existing.getId());
    }

    @Test
    void aBlankMessageForARecipientIsRejected() {
        when(broadcastRepository.saveAndFlush(any()))
                .thenAnswer(invocation -> withId(invocation.getArgument(0)));

        assertThatThrownBy(
                        () ->
                                service.createBroadcast(
                                        WORKSPACE_ID,
                                        new CreateBroadcastRequest(
                                                "{{firstName}}",
                                                null,
                                                List.of(
                                                        new BroadcastRecipientRequest(
                                                                UUID.randomUUID(),
                                                                null,
                                                                Map.of("firstName", " "))))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("The message for recipient 1 is empty.");
    }

    @Test
    void aRecipientNeedsExactlyOneOfConversationIdAndContactId() {
        when(broadcastRepository.saveAndFlush(any()))
                .thenAnswer(invocation -> withId(invocation.getArgument(0)));

        assertThatThrownBy(
                        () ->
                                service.createBroadcast(
                                        WORKSPACE_ID,
                                        new CreateBroadcastRequest(
                                                "Hello",
                                                null,
                                                List.of(
                                                        new BroadcastRecipientRequest(
                                                                null, null, null)))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Recipient 1 needs either a conversationId or a contactId.");
    }

    @SuppressWarnings("unchecked")
    private List<BroadcastRecipient> savedRecipients() {
        ArgumentCaptor<List<BroadcastRecipient>> captor = ArgumentCaptor.forClass(List.class);
        verify(recipientRepository).saveAll(captor.capture());

        return captor.getValue();
    }

    private static Broadcast withId(Broadcast broadcast) {
        if (broadcast.getId() == null) {
            broadcast.setId(UUID.randomUUID());
        }

        return broadcast;
    }

    private static Conversation conversation() {
        Contact contact = new Contact();
        contact.setId(UUID.randomUUID());

        Conversation conversation = new Conversation();
        conversation.setId(UUID.randomUUID());
        conversation.setContact(contact);

        return conversation;
    }
}
