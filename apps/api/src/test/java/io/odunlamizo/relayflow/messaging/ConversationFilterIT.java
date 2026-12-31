package io.odunlamizo.relayflow.messaging;

// Docs: docs/codebase-components.md#backend-tests

import static org.assertj.core.api.Assertions.assertThat;

import io.odunlamizo.relayflow.messaging.dto.ConversationResponse;
import io.odunlamizo.relayflow.support.ApplicationIntegrationTest;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class ConversationFilterIT extends ApplicationIntegrationTest {

    @Autowired private MessagingService messagingService;

    @Test
    void conversationsAreFilteredByChannelAccountAndContact() {
        UUID workspaceId = workspace();
        UUID channelId = channel(workspaceId);
        UUID otherChannelId = channel(workspaceId);
        UUID contactId = contact(workspaceId);
        UUID otherContactId = contact(workspaceId);
        UUID first = conversation(workspaceId, contactId, channelId);
        UUID second = conversation(workspaceId, otherContactId, channelId);
        UUID third = conversation(workspaceId, contactId, otherChannelId);

        assertThat(list(workspaceId, null, channelId)).containsExactlyInAnyOrder(first, second);
        assertThat(list(workspaceId, contactId, null)).containsExactlyInAnyOrder(first, third);
        assertThat(list(workspaceId, contactId, channelId)).containsExactly(first);
        assertThat(list(workspaceId, null, null)).containsExactlyInAnyOrder(first, second, third);
        assertThat(list(workspace(), null, channelId)).isEmpty();
    }

    private List<UUID> list(UUID workspaceId, UUID contactId, UUID channelAccountId) {
        return messagingService
                .listConversations(workspaceId, contactId, channelAccountId, 0, 30)
                .items()
                .stream()
                .map(ConversationResponse::id)
                .toList();
    }
}
