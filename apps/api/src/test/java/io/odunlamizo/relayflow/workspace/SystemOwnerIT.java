package io.odunlamizo.relayflow.workspace;

// Docs: docs/codebase-components.md#backend-tests

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.odunlamizo.relayflow.support.ApplicationIntegrationTest;
import io.odunlamizo.relayflow.workspace.domain.WorkspacePermission;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

class SystemOwnerIT extends ApplicationIntegrationTest {

    @Autowired private MockMvc mvc;

    @Test
    void onlyTheSystemOwnerCreatesWorkspaces() throws Exception {
        UUID ownerId = systemOwner();
        UUID memberId = user();
        member(workspace(), memberId, "OWNER");

        createWorkspace(ownerId).andExpect(status().isCreated());
        createWorkspace(memberId).andExpect(status().isForbidden());
    }

    @Test
    void transferMovesEveryWorkspace() throws Exception {
        UUID ownerId = systemOwner();
        UUID newOwnerId = user();
        UUID joined = workspace();
        UUID notJoined = workspace();
        UUID removedFrom = workspace();
        member(joined, ownerId, "OWNER");
        member(notJoined, ownerId, "OWNER");
        member(removedFrom, ownerId, "OWNER");
        member(joined, newOwnerId, "MEMBER");
        member(removedFrom, newOwnerId, "MEMBER");
        jdbc.update(
                "update workspace_members set deleted_at = now()"
                        + " where workspace_id = ? and user_id = ?",
                removedFrom,
                newOwnerId);

        transfer(ownerId, newOwnerId).andExpect(status().isNoContent());
        flushAndClear();

        for (UUID workspaceId : new UUID[] {joined, notJoined, removedFrom}) {
            assertThat(role(workspaceId, newOwnerId)).isEqualTo("OWNER");
            assertThat(role(workspaceId, ownerId)).isEqualTo("MEMBER");
        }

        assertThat(
                        jdbc.queryForObject(
                                "select count(*) from workspace_member_permissions p"
                                        + " join workspace_members m on m.id = p.workspace_member_id"
                                        + " where m.workspace_id = ? and m.user_id = ?",
                                Integer.class,
                                joined,
                                ownerId))
                .isEqualTo(WorkspacePermission.values().length);
        mvc.perform(
                        get("/auth/me")
                                .with(SecurityMockMvcRequestPostProcessors.user(email(newOwnerId))))
                .andExpect(jsonPath("$.systemOwner").value(true));
        mvc.perform(get("/auth/me").with(SecurityMockMvcRequestPostProcessors.user(email(ownerId))))
                .andExpect(jsonPath("$.systemOwner").value(false));
        createWorkspace(ownerId).andExpect(status().isForbidden());
        createWorkspace(newOwnerId).andExpect(status().isCreated());
    }

    @Test
    void onlyTheSystemOwnerTransfersOwnership() throws Exception {
        systemOwner();
        UUID memberId = user();

        transfer(memberId, memberId).andExpect(status().isForbidden());
    }

    @Test
    void ownershipCannotBeTransferredToAnUnknownUser() throws Exception {
        transfer(systemOwner(), UUID.randomUUID()).andExpect(status().isNotFound());
    }

    @Test
    void ownershipCannotBeTransferredToYourself() throws Exception {
        UUID ownerId = systemOwner();

        transfer(ownerId, ownerId).andExpect(status().isConflict());
    }

    private ResultActions createWorkspace(UUID userId) throws Exception {
        return mvc.perform(
                post("/workspaces")
                        .with(SecurityMockMvcRequestPostProcessors.user(email(userId)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"New workspace\"}"));
    }

    private ResultActions transfer(UUID callerId, UUID newOwnerId) throws Exception {
        return mvc.perform(
                put("/system-owner")
                        .param("userId", newOwnerId.toString())
                        .with(SecurityMockMvcRequestPostProcessors.user(email(callerId))));
    }

    private UUID systemOwner() {
        UUID id = user();
        jdbc.update("update users set system_owner = true where id = ?", id);

        return id;
    }

    private void member(UUID workspaceId, UUID userId, String role) {
        jdbc.update(
                "insert into workspace_members (workspace_id, user_id, role) values (?, ?, ?)",
                workspaceId,
                userId,
                role);
    }

    private String role(UUID workspaceId, UUID userId) {
        return jdbc.queryForObject(
                "select role from workspace_members"
                        + " where workspace_id = ? and user_id = ? and deleted_at is null",
                String.class,
                workspaceId,
                userId);
    }

    private static String email(UUID userId) {
        return userId + "@example.com";
    }
}
