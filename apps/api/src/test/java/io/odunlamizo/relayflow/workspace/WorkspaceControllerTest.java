package io.odunlamizo.relayflow.workspace;

// Docs: docs/codebase-components.md#backend-tests

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.odunlamizo.relayflow.authentication.SecurityUtils;
import io.odunlamizo.relayflow.workspace.domain.ContactAccess;
import io.odunlamizo.relayflow.workspace.dto.CreateWorkspaceRequest;
import io.odunlamizo.relayflow.workspace.dto.WorkspaceResponse;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

@WebMvcTest(WorkspaceController.class)
@AutoConfigureMockMvc(addFilters = false)
class WorkspaceControllerTest {

    @Autowired private MockMvc mockMvc;

    @Autowired private ObjectMapper objectMapper;

    @MockBean private WorkspaceService workspaceService;

    @MockBean private WorkspaceAuthorizationService workspaceAuthorizationService;

    @MockBean private SecurityUtils securityUtils;

    @Test
    void listWorkspaces() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID workspaceId = UUID.randomUUID();
        when(securityUtils.resolveUserId(any())).thenReturn(userId);
        when(workspaceService.listWorkspaces(userId))
                .thenReturn(
                        List.of(
                                new WorkspaceResponse(
                                        workspaceId,
                                        "Acme",
                                        List.of(),
                                        List.of(),
                                        ContactAccess.ALL,
                                        null,
                                        Instant.parse("2026-05-26T10:00:00Z"))));

        mockMvc.perform(get("/workspaces"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(workspaceId.toString()))
                .andExpect(jsonPath("$[0].name").value("Acme"));
    }

    @Test
    void createsWorkspace() throws Exception {
        UUID workspaceId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        when(securityUtils.resolveUserId(any())).thenReturn(userId);
        when(workspaceService.createWorkspace(any(CreateWorkspaceRequest.class), eq(userId)))
                .thenReturn(
                        new WorkspaceResponse(
                                workspaceId,
                                "RelayFlow",
                                List.of(),
                                List.of(),
                                ContactAccess.ALL,
                                null,
                                Instant.parse("2026-05-26T10:00:00Z")));

        mockMvc.perform(
                        post("/workspaces")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        objectMapper.writeValueAsString(
                                                new CreateWorkspaceRequest("RelayFlow"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(workspaceId.toString()))
                .andExpect(jsonPath("$.name").value("RelayFlow"));
    }

    @Test
    void createWorkspaceReturns403WhenCallerOwnsNoWorkspace() throws Exception {
        when(workspaceService.createWorkspace(any(CreateWorkspaceRequest.class), any()))
                .thenThrow(
                        new ResponseStatusException(
                                HttpStatus.FORBIDDEN,
                                "Only the administrator can create workspaces"));

        mockMvc.perform(
                        post("/workspaces")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        objectMapper.writeValueAsString(
                                                new CreateWorkspaceRequest("RelayFlow"))))
                .andExpect(status().isForbidden());
    }
}
