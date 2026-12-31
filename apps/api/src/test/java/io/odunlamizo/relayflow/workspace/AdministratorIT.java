package io.odunlamizo.relayflow.workspace;

// Docs: docs/codebase-components.md#backend-tests

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.odunlamizo.relayflow.support.ApplicationIntegrationTest;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

class AdministratorIT extends ApplicationIntegrationTest {

    @Autowired private MockMvc mvc;

    @Test
    void onlyTheAdministratorCreatesWorkspaces() throws Exception {
        UUID administratorId = administrator();
        UUID memberId = user();
        member(workspace(), memberId, "MANAGER");

        createWorkspace(administratorId).andExpect(status().isCreated());
        createWorkspace(memberId).andExpect(status().isForbidden());
    }

    @Test
    void transferMovesEveryWorkspace() throws Exception {
        UUID administratorId = administrator();
        UUID newAdministratorId = user();
        UUID joined = workspace();
        UUID notJoined = workspace();
        UUID removedFrom = workspace();
        member(joined, administratorId, "ADMINISTRATOR");
        member(notJoined, administratorId, "ADMINISTRATOR");
        member(removedFrom, administratorId, "ADMINISTRATOR");
        member(joined, newAdministratorId, "MEMBER");
        member(removedFrom, newAdministratorId, "MEMBER");
        jdbc.update(
                "update workspace_members set deleted_at = now()"
                        + " where workspace_id = ? and user_id = ?",
                removedFrom,
                newAdministratorId);

        transfer(administratorId, newAdministratorId).andExpect(status().isNoContent());
        flushAndClear();

        for (UUID workspaceId : new UUID[] {joined, notJoined, removedFrom}) {
            assertThat(role(workspaceId, newAdministratorId)).isEqualTo("ADMINISTRATOR");
            assertThat(role(workspaceId, administratorId)).isEqualTo("MANAGER");
        }

        mvc.perform(
                        get("/auth/me")
                                .with(
                                        SecurityMockMvcRequestPostProcessors.user(
                                                email(administratorId))))
                .andExpect(jsonPath("$.administrator").value(false));
        createWorkspace(administratorId).andExpect(status().isForbidden());
        createWorkspace(newAdministratorId).andExpect(status().isCreated());
    }

    @Test
    void onlyTheAdministratorTransfersTheRole() throws Exception {
        administrator();
        UUID memberId = user();

        transfer(memberId, memberId).andExpect(status().isForbidden());
    }

    @Test
    void roleCannotBeTransferredToAnUnknownUser() throws Exception {
        transfer(administrator(), UUID.randomUUID()).andExpect(status().isNotFound());
    }

    @Test
    void roleCannotBeTransferredToYourself() throws Exception {
        UUID administratorId = administrator();

        transfer(administratorId, administratorId).andExpect(status().isConflict());
    }

    private ResultActions createWorkspace(UUID userId) throws Exception {
        return mvc.perform(
                post("/workspaces")
                        .with(SecurityMockMvcRequestPostProcessors.user(email(userId)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"New workspace\"}"));
    }

    private ResultActions transfer(UUID callerId, UUID newAdministratorId) throws Exception {
        return mvc.perform(
                put("/administrator")
                        .param("userId", newAdministratorId.toString())
                        .with(SecurityMockMvcRequestPostProcessors.user(email(callerId))));
    }

    private UUID administrator() {
        UUID id = user();
        jdbc.update("update users set administrator = true where id = ?", id);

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
