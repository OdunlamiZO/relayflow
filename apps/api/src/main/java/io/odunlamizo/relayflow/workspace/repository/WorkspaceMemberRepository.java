package io.odunlamizo.relayflow.workspace.repository;

// Docs: docs/codebase-components.md#workspace-repositories

import io.odunlamizo.relayflow.workspace.domain.WorkspaceMember;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WorkspaceMemberRepository extends JpaRepository<WorkspaceMember, UUID> {

    @Query("select m from WorkspaceMember m where m.userId = :userId")
    List<WorkspaceMember> findByUser(@Param("userId") UUID userId);

    @Query("select m from WorkspaceMember m where m.workspaceId = :workspaceId")
    List<WorkspaceMember> findByWorkspace(@Param("workspaceId") UUID workspaceId);

    @Query("select m from WorkspaceMember m where m.workspaceId = :workspaceId and m.id = :id")
    Optional<WorkspaceMember> findInWorkspace(
            @Param("workspaceId") UUID workspaceId, @Param("id") UUID id);

    @Query(
            "select m from WorkspaceMember m where m.workspaceId = :workspaceId and m.userId = :userId")
    Optional<WorkspaceMember> findByWorkspaceAndUser(
            @Param("workspaceId") UUID workspaceId, @Param("userId") UUID userId);

    /** Adds the user to workspaces they aren't in, restoring removed memberships. */
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(
            nativeQuery = true,
            value =
                    """
                    insert into workspace_members (workspace_id, user_id, role)
                    select w.id, :userId, 'OWNER' from workspaces w where w.deleted_at is null
                    on conflict (workspace_id, user_id)
                    do update set role = 'OWNER', deleted_at = null
                    """)
    void makeOwnerOfAllWorkspaces(@Param("userId") UUID userId);

    @Modifying
    @Query("UPDATE WorkspaceMember m SET m.deletedAt = :now WHERE m.workspaceId = :workspaceId")
    void softDeleteByWorkspace(@Param("workspaceId") UUID workspaceId, @Param("now") Instant now);
}
