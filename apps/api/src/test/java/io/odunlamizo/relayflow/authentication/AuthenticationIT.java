package io.odunlamizo.relayflow.authentication;

// Docs: docs/codebase-components.md#backend-tests

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import dev.samstevens.totp.code.DefaultCodeGenerator;
import io.odunlamizo.relayflow.profile.TwoFactorService;
import io.odunlamizo.relayflow.security.CredentialEncryptionService;
import io.odunlamizo.relayflow.support.ApplicationIntegrationTest;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

class AuthenticationIT extends ApplicationIntegrationTest {

    @Autowired private MockMvc mvc;
    @Autowired private PasswordEncoder encoder;
    @Autowired private TwoFactorService twoFactorService;
    @Autowired private CredentialEncryptionService encryptionService;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void bootstrapCreatesAdministratorAndSessionAndCannotRunTwice() throws Exception {
        mvc.perform(get("/auth/bootstrap-status"))
                .andExpect(jsonPath("$.bootstrapped").value(false));

        var result =
                mvc.perform(
                                post("/auth/bootstrap")
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(
                                                """
                                {"email":"administrator@example.com","name":"Administrator",
                                 "password":"Strong-password-123!","workspaceName":"My workspace"}
                                """))
                        .andExpect(status().isOk())
                        .andReturn();
        flushAndClear();

        assertThat(jdbc.queryForObject("select count(*) from users", Integer.class)).isEqualTo(1);
        assertThat(jdbc.queryForObject("select role from workspace_members", String.class))
                .isEqualTo("ADMINISTRATOR");
        String hash = jdbc.queryForObject("select credential from user_identities", String.class);
        assertThat(encoder.matches("Strong-password-123!", hash)).isTrue();
        MockHttpSession session = (MockHttpSession) result.getRequest().getSession(false);
        assertThat(session).isNotNull();
        mvc.perform(get("/auth/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("administrator@example.com"))
                .andExpect(jsonPath("$.administrator").value(true));
        mvc.perform(
                        post("/auth/bootstrap")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        """
                                {"email":"another@example.com","name":"Another",
                                 "password":"Strong-password-123!","workspaceName":"Another workspace"}
                                """))
                .andExpect(status().isConflict());
        assertThat(jdbc.queryForObject("select count(*) from users", Integer.class)).isEqualTo(1);
    }

    @Test
    void loginSessionSurvivesRequestsAndLogoutInvalidatesIt() throws Exception {
        UUID id = passwordUser();
        String email = id + "@example.com";
        var result =
                mvc.perform(
                                post("/auth/login")
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(
                                                "{\"email\":\""
                                                        + email
                                                        + "\",\"password\":\"Old-password-123!\"}"))
                        .andExpect(status().isOk())
                        .andReturn();
        MockHttpSession session = (MockHttpSession) result.getRequest().getSession(false);
        assertThat(session).isNotNull();
        mvc.perform(get("/auth/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email));
        mvc.perform(post("/auth/logout").session(session)).andExpect(status().isNoContent());
        assertThat(session.isInvalid()).isTrue();
    }

    @Test
    void loginWithAWrongPasswordIsUnauthorized() throws Exception {
        UUID id = passwordUser();

        mvc.perform(
                        post("/auth/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        "{\"email\":\""
                                                + id
                                                + "@example.com\",\"password\":\"Wrong-password-123!\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Invalid email or password."));
    }

    @Test
    void loginMatchesEmailRegardlessOfCase() throws Exception {
        UUID id = passwordUser();
        String email = id + "@example.com";
        var result =
                mvc.perform(
                                post("/auth/login")
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(
                                                "{\"email\":\""
                                                        + email.toUpperCase()
                                                        + "\",\"password\":\"Old-password-123!\"}"))
                        .andExpect(status().isOk())
                        .andReturn();
        MockHttpSession session = (MockHttpSession) result.getRequest().getSession(false);

        mvc.perform(get("/auth/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email));
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void twoFactorChallengeAcceptsACorrectCodeAfterAWrongOne() throws Exception {
        UUID userId = user();

        try {
            String secret = enableTwoFactor(userId);
            String token = twoFactorChallenge(userId);

            submitCode(token, "000000").andExpect(status().isBadRequest());
            submitCode(token, currentCode(secret)).andExpect(status().isOk());
        } finally {
            jdbc.update("delete from users where id = ?", userId);
        }
    }

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void twoFactorChallengeStopsAcceptingCodesAfterFiveWrongOnes() throws Exception {
        UUID userId = user();

        try {
            String secret = enableTwoFactor(userId);
            String token = twoFactorChallenge(userId);

            for (int attempt = 0; attempt < 5; attempt++) {
                submitCode(token, "000000")
                        .andExpect(status().isBadRequest())
                        .andExpect(
                                jsonPath("$.message")
                                        .value("Invalid authenticator code. Please try again."));
            }

            submitCode(token, currentCode(secret))
                    .andExpect(status().isBadRequest())
                    .andExpect(
                            jsonPath("$.message")
                                    .value("Too many incorrect codes. Please log in again."));
        } finally {
            jdbc.update("delete from users where id = ?", userId);
        }
    }

    @Test
    void requestWithoutAValidSessionIsUnauthorized() throws Exception {
        mvc.perform(get("/workspaces")).andExpect(status().isUnauthorized());

        MockHttpSession sessionWithoutLogin = new MockHttpSession();

        mvc.perform(get("/workspaces").session(sessionWithoutLogin))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void workspaceDataIsForbiddenToNonMembers() throws Exception {
        UUID userId = passwordUser();
        MockHttpSession session = login(userId);
        UUID workspaceId = workspace();
        UUID conversationId = conversation(workspaceId, contact(workspaceId), channel(workspaceId));
        String workspace = workspaceId.toString();

        mvc.perform(get("/conversations").param("workspaceId", workspace).session(session))
                .andExpect(status().isForbidden());
        mvc.perform(
                        get("/conversations/" + conversationId + "/messages")
                                .param("workspaceId", workspace)
                                .session(session))
                .andExpect(status().isForbidden());
        mvc.perform(get("/contacts").param("workspaceId", workspace).session(session))
                .andExpect(status().isForbidden());
        mvc.perform(get("/workflows").param("workspaceId", workspace).session(session))
                .andExpect(status().isForbidden());

        jdbc.update(
                "insert into workspace_members (workspace_id, user_id, role) values (?, ?, 'MEMBER')",
                workspaceId,
                userId);

        mvc.perform(
                        get("/conversations/" + conversationId + "/messages")
                                .param("workspaceId", workspace)
                                .session(session))
                .andExpect(status().isOk());
    }

    @Test
    void passwordResetChangesCredentialAndTokenCannotBeReused() throws Exception {
        UUID id = passwordUser();
        UUID token = resetToken(id, false);
        reset(token, "New-password-123!").andExpect(status().isNoContent());
        flushAndClear();
        String hash =
                jdbc.queryForObject(
                        "select credential from user_identities where user_id = ?",
                        String.class,
                        id);
        assertThat(encoder.matches("New-password-123!", hash)).isTrue();
        assertThat(encoder.matches("Old-password-123!", hash)).isFalse();
        assertThat(
                        jdbc.queryForObject(
                                "select used_at is not null from password_reset_tokens where token = ?",
                                Boolean.class,
                                token))
                .isTrue();
        reset(token, "Another-password-123!").andExpect(status().isBadRequest());
    }

    @Test
    void expiredResetTokenCannotChangePassword() throws Exception {
        UUID id = passwordUser();
        UUID token = resetToken(id, true);
        reset(token, "New-password-123!").andExpect(status().isBadRequest());
        flushAndClear();
        String hash =
                jdbc.queryForObject(
                        "select credential from user_identities where user_id = ?",
                        String.class,
                        id);
        assertThat(encoder.matches("Old-password-123!", hash)).isTrue();
        assertThat(
                        jdbc.queryForObject(
                                "select used_at is null from password_reset_tokens where token = ?",
                                Boolean.class,
                                token))
                .isTrue();
    }

    private MockHttpSession login(UUID userId) throws Exception {
        var result =
                mvc.perform(
                                post("/auth/login")
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(
                                                "{\"email\":\""
                                                        + userId
                                                        + "@example.com\",\"password\":\"Old-password-123!\"}"))
                        .andExpect(status().isOk())
                        .andReturn();

        return (MockHttpSession) result.getRequest().getSession(false);
    }

    private UUID passwordUser() {
        UUID id = user();
        jdbc.update(
                "insert into user_identities (user_id, provider, provider_subject, credential, verified)"
                        + " values (?, 'EMAIL', ?, ?, true)",
                id,
                id + "@example.com",
                encoder.encode("Old-password-123!"));
        return id;
    }

    private String enableTwoFactor(UUID userId) {
        String secret = twoFactorService.generateSecret();
        jdbc.update(
                "insert into user_mfa_methods (user_id, type, credential, enabled)"
                        + " values (?, 'TOTP', ?, true)",
                userId,
                encryptionService.encrypt(secret));

        return secret;
    }

    private String twoFactorChallenge(UUID userId) {
        String token = UUID.randomUUID().toString();
        jdbc.update(
                "insert into two_factor_challenges (user_id, token, expires_at)"
                        + " values (?, ?, now() + interval '5 minutes')",
                userId,
                token);

        return token;
    }

    private String currentCode(String secret) throws Exception {
        return new DefaultCodeGenerator().generate(secret, Instant.now().getEpochSecond() / 30);
    }

    private org.springframework.test.web.servlet.ResultActions submitCode(String token, String otp)
            throws Exception {
        return mvc.perform(
                post("/auth/login/2fa")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"challengeToken\":\"" + token + "\",\"otp\":\"" + otp + "\"}"));
    }

    private UUID resetToken(UUID userId, boolean expired) {
        UUID token = UUID.randomUUID();
        jdbc.update(
                "insert into password_reset_tokens (user_id, token, expires_at)"
                        + " values (?, ?, now() + (? * interval '1 hour'))",
                userId,
                token,
                expired ? -1 : 1);
        return token;
    }

    private org.springframework.test.web.servlet.ResultActions reset(UUID token, String password)
            throws Exception {
        return mvc.perform(
                post("/auth/reset-password/" + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"newPassword\":\"" + password + "\"}"));
    }
}
