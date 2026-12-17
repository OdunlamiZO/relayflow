package io.odunlamizo.relayflow.broadcast.repository;

// Docs: docs/codebase-components.md#broadcast-repositories

import io.odunlamizo.relayflow.broadcast.domain.BroadcastRecipient;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BroadcastRecipientRepository extends JpaRepository<BroadcastRecipient, UUID> {

    @Query(
            """
            select r from BroadcastRecipient r, Broadcast b
            where b.id = r.broadcastId
              and r.status = io.odunlamizo.relayflow.broadcast.domain.BroadcastRecipientStatus.PENDING
            order by b.createdAt, r.position
            """)
    List<BroadcastRecipient> findNextPending(Pageable pageable);

    @Query(
            "select r from BroadcastRecipient r where r.broadcastId = :broadcastId"
                    + " order by r.position")
    List<BroadcastRecipient> findByBroadcast(
            @Param("broadcastId") UUID broadcastId, Pageable pageable);

    @Query(
            "select r.status, count(r) from BroadcastRecipient r"
                    + " where r.broadcastId = :broadcastId group by r.status")
    List<Object[]> countByStatus(@Param("broadcastId") UUID broadcastId);
}
