package io.odunlamizo.relayflow.broadcast;

// Docs: docs/codebase-components.md#backend-tests

import static org.assertj.core.api.Assertions.assertThat;

import io.odunlamizo.relayflow.broadcast.domain.BroadcastRecipientStatus;
import io.odunlamizo.relayflow.broadcast.domain.BroadcastStatus;
import io.odunlamizo.relayflow.broadcast.dto.BroadcastRecipientRequest;
import io.odunlamizo.relayflow.broadcast.dto.BroadcastRecipientResponse;
import io.odunlamizo.relayflow.broadcast.dto.BroadcastResponse;
import io.odunlamizo.relayflow.broadcast.dto.CreateBroadcastRequest;
import io.odunlamizo.relayflow.support.ApplicationIntegrationTest;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class BroadcastIT extends ApplicationIntegrationTest {

    @Autowired private BroadcastService broadcastService;

    @Autowired private BroadcastDispatcher broadcastDispatcher;

    @Test
    void broadcastIsSentInTheBackgroundAndCompletes() {
        UUID workspaceId = workspace();
        UUID channelId = channel(workspaceId);
        jdbc.update("update channel_accounts set status = 'DISABLED' where id = ?", channelId);
        UUID conversationId = conversation(workspaceId, contact(workspaceId), channelId);
        CreateBroadcastRequest request =
                new CreateBroadcastRequest(
                        "Hi {{firstName}}",
                        "announcement-1",
                        List.of(
                                new BroadcastRecipientRequest(
                                        conversationId, null, Map.of("firstName", "Ade")),
                                new BroadcastRecipientRequest(
                                        UUID.randomUUID(), null, Map.of("firstName", "Bola"))));

        BroadcastResponse created = broadcastService.createBroadcast(workspaceId, request);
        flushAndClear();

        assertThat(created.status()).isEqualTo(BroadcastStatus.SENDING);
        assertThat(created.counts().pending()).isEqualTo(1);
        assertThat(created.counts().skipped()).isEqualTo(1);
        assertThat(broadcastService.createBroadcast(workspaceId, request).id())
                .isEqualTo(created.id());

        broadcastDispatcher.sendDue();
        flushAndClear();

        BroadcastResponse finished = broadcastService.getBroadcast(workspaceId, created.id());
        assertThat(finished.status()).isEqualTo(BroadcastStatus.COMPLETED);
        assertThat(finished.completedAt()).isNotNull();
        assertThat(finished.counts().failed()).isEqualTo(1);
        assertThat(finished.counts().skipped()).isEqualTo(1);

        List<BroadcastRecipientResponse> recipients =
                broadcastService.listRecipients(workspaceId, created.id(), 0, 50).items();
        assertThat(recipients)
                .extracting(BroadcastRecipientResponse::status)
                .containsExactly(BroadcastRecipientStatus.FAILED, BroadcastRecipientStatus.SKIPPED);
        assertThat(recipients.get(0).error()).contains("disconnected");
    }
}
