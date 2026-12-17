package io.odunlamizo.relayflow.broadcast.repository;

// Docs: docs/codebase-components.md#broadcast-repositories

import io.odunlamizo.relayflow.broadcast.domain.Broadcast;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface BroadcastRepository extends JpaRepository<Broadcast, UUID> {

    @Query("select b from Broadcast b where b.id = :id and b.workspaceId = :workspaceId")
    Optional<Broadcast> findInWorkspace(
            @Param("id") UUID id, @Param("workspaceId") UUID workspaceId);

    @Query(
            "select b from Broadcast b where b.workspaceId = :workspaceId"
                    + " and b.reference = :reference")
    Optional<Broadcast> findByReference(
            @Param("workspaceId") UUID workspaceId, @Param("reference") String reference);

    @Modifying
    @Transactional
    @Query(
            """
            update Broadcast b
            set b.status = io.odunlamizo.relayflow.broadcast.domain.BroadcastStatus.COMPLETED,
                b.completedAt = :now
            where b.status = io.odunlamizo.relayflow.broadcast.domain.BroadcastStatus.SENDING
              and not exists (
                  select r.id from BroadcastRecipient r
                  where r.broadcastId = b.id
                    and r.status = io.odunlamizo.relayflow.broadcast.domain.BroadcastRecipientStatus.PENDING)
            """)
    int completeFinished(@Param("now") Instant now);
}
