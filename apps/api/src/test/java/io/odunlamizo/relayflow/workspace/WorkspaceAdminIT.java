package io.odunlamizo.relayflow.workspace;

// Docs: docs/codebase-components.md#backend-tests

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.odunlamizo.relayflow.support.ApplicationIntegrationTest;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

class WorkspaceAdminIT extends ApplicationIntegrationTest {

    @Autowired private MockMvc mvc;

    private UUID workspaceId;
    private Member owner;
    private Member admin;
    private Member otherAdmin;
    private Member member;

    private record Member(UUID id, UUID userId) {}

    @BeforeEach
    void createMembers() {
        workspaceId = workspace();
        owner = member("OWNER");
        admin = member("ADMIN");
        otherAdmin = member("ADMIN");
        member = member("MEMBER");
    }

    @Test
    void adminsManageTheWorkspaceAndItsMembers() throws Exception {
        perform(admin, get(path("/invites"))).andExpect(status().isOk());
        perform(
                        admin,
                        patch("/workspaces/" + workspaceId)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"name\":\"Renamed\"}"))
                .andExpect(status().isOk());
        update(admin, member, "{\"permissions\":[\"INBOX\"]}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.permissions[0]").value("INBOX"));
        perform(admin, delete(memberPath(member))).andExpect(status().isNoContent());
    }

    @Test
    void membersDoNotManageTheWorkspace() throws Exception {
        perform(member, get(path("/invites"))).andExpect(status().isForbidden());
        update(member, member, "{\"role\":\"ADMIN\",\"permissions\":[]}")
                .andExpect(status().isForbidden());
    }

    @Test
    void onlyTheOwnerAddsAndRemovesAdmins() throws Exception {
        String promote = "{\"role\":\"ADMIN\",\"permissions\":[]}";
        String demote = "{\"role\":\"MEMBER\",\"permissions\":[]}";

        update(admin, member, promote).andExpect(status().isForbidden());
        update(admin, otherAdmin, demote).andExpect(status().isForbidden());
        perform(admin, delete(memberPath(otherAdmin))).andExpect(status().isForbidden());

        update(owner, member, promote)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"));
        update(owner, otherAdmin, demote)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("MEMBER"));
        perform(owner, delete(memberPath(admin))).andExpect(status().isNoContent());
    }

    @Test
    void theOwnerCannotBeChangedOrRemoved() throws Exception {
        update(admin, owner, "{\"permissions\":[]}").andExpect(status().isConflict());
        update(admin, member, "{\"role\":\"OWNER\",\"permissions\":[]}")
                .andExpect(status().isConflict());
        perform(admin, delete(memberPath(owner))).andExpect(status().isConflict());
        perform(admin, post(memberPath(owner) + "/reset-password"))
                .andExpect(status().isConflict());
    }

    @Test
    void aRemovedMemberCanAcceptANewInvite() throws Exception {
        perform(owner, delete(memberPath(admin))).andExpect(status().isNoContent());
        UUID token = UUID.randomUUID();
        UUID inviteId = UUID.randomUUID();
        jdbc.update(
                "insert into workspace_invites"
                        + " (id, workspace_id, invited_by, email, token, expires_at)"
                        + " values (?, ?, ?, ?, ?, now() + interval '1 day')",
                inviteId,
                workspaceId,
                owner.userId(),
                admin.userId() + "@example.com",
                token);
        jdbc.update(
                "insert into workspace_invite_permissions (workspace_invite_id, permission)"
                        + " values (?, 'INBOX')",
                inviteId);

        perform(admin, post("/invites/" + token + "/accept")).andExpect(status().isCreated());

        assertRejoinedAsMember();
    }

    @Test
    void aRemovedMemberCanBeAddedAgain() throws Exception {
        perform(owner, delete(memberPath(admin))).andExpect(status().isNoContent());

        perform(
                        owner,
                        post(path("/members"))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        "{\"email\":\""
                                                + admin.userId()
                                                + "@example.com\",\"permissions\":[\"INBOX\"]}"))
                .andExpect(status().isCreated());

        assertRejoinedAsMember();
    }

    private void assertRejoinedAsMember() throws Exception {
        String rejoined = "$[?(@.userId == '" + admin.userId() + "')]";

        perform(owner, get(path("/members")))
                .andExpect(jsonPath(rejoined + ".role").value("MEMBER"))
                .andExpect(jsonPath(rejoined + ".permissions[*]").value("INBOX"));
    }

    private ResultActions update(Member caller, Member target, String body) throws Exception {
        return perform(
                caller,
                patch(memberPath(target)).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private ResultActions perform(Member caller, MockHttpServletRequestBuilder request)
            throws Exception {
        ResultActions result =
                mvc.perform(
                        request.with(
                                SecurityMockMvcRequestPostProcessors.user(
                                        caller.userId() + "@example.com")));
        flushAndClear();

        return result;
    }

    private String path(String suffix) {
        return "/workspaces/" + workspaceId + suffix;
    }

    private String memberPath(Member target) {
        return path("/members/" + target.id());
    }

    private Member member(String role) {
        Member created = new Member(UUID.randomUUID(), user());
        jdbc.update(
                "insert into workspace_members (id, workspace_id, user_id, role)"
                        + " values (?, ?, ?, ?)",
                created.id(),
                workspaceId,
                created.userId(),
                role);

        return created;
    }
}
