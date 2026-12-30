package io.odunlamizo.relayflow.workspace.repository;

// Docs: docs/codebase-components.md#workspace-repositories

import io.odunlamizo.relayflow.workspace.domain.WorkspaceMember;
import io.odunlamizo.relayflow.workspace.domain.WorkspacePermission;
import io.odunlamizo.relayflow.workspace.domain.WorkspaceRole;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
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

    @Modifying(flushAutomatically = true)
    @Query(
            nativeQuery = true,
            value =
                    """
                    update workspace_members set deleted_at = null, joined_at = now()
                    where workspace_id = :workspaceId and user_id = :userId
                      and deleted_at is not null
                    """)
    void restoreRemoved(@Param("workspaceId") UUID workspaceId, @Param("userId") UUID userId);

    /** Reuses a removed membership's row, since each user has only one per workspace. */
    default WorkspaceMember addMember(
            UUID workspaceId, UUID userId, Set<WorkspacePermission> permissions) {
        restoreRemoved(workspaceId, userId);

        WorkspaceMember member =
                findByWorkspaceAndUser(workspaceId, userId).orElseGet(WorkspaceMember::new);
        member.setWorkspaceId(workspaceId);
        member.setUserId(userId);
        member.setRole(WorkspaceRole.MEMBER);
        member.setPermissions(new LinkedHashSet<>(permissions));

        return save(member);
    }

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
