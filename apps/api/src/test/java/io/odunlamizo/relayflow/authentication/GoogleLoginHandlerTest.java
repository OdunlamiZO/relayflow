package io.odunlamizo.relayflow.authentication;

// Docs: docs/codebase-components.md#backend-tests

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.odunlamizo.relayflow.authentication.domain.User;
import io.odunlamizo.relayflow.authentication.repository.UserRepository;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;

@ExtendWith(MockitoExtension.class)
class GoogleLoginHandlerTest {

    private static final String WEB_BASE_URL = "https://web.example.com";

    private static final String EMAIL = "person@example.com";

    @Mock private UserRepository userRepository;

    @Mock private TwoFactorChallengeService twoFactorChallengeService;

    private GoogleLoginHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GoogleLoginHandler(userRepository, twoFactorChallengeService, WEB_BASE_URL);
    }

    @Test
    void userWithoutTwoFactorGoesStraightToTheApp() throws Exception {
        User user = new User();
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(twoFactorChallengeService.hasTwoFactorEnabled(user)).thenReturn(false);
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpSession session = new MockHttpSession();
        request.setSession(session);
        MockHttpServletResponse response = new MockHttpServletResponse();

        handler.onAuthenticationSuccess(request, response, googleAuthentication());

        assertThat(response.getRedirectedUrl()).isEqualTo(WEB_BASE_URL);
        assertThat(session.isInvalid()).isFalse();
        verify(twoFactorChallengeService, never()).issueChallenge(any());
    }

    @Test
    void userWithTwoFactorLosesSessionAndGetsChallenge() throws Exception {
        User user = new User();
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
        when(twoFactorChallengeService.hasTwoFactorEnabled(user)).thenReturn(true);
        when(twoFactorChallengeService.issueChallenge(user)).thenReturn("challenge-token");
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpSession session = new MockHttpSession();
        request.setSession(session);
        MockHttpServletResponse response = new MockHttpServletResponse();

        handler.onAuthenticationSuccess(request, response, googleAuthentication());

        assertThat(response.getRedirectedUrl())
                .isEqualTo(WEB_BASE_URL + "/login?challenge=challenge-token");
        assertThat(session.isInvalid()).isTrue();
    }

    @Test
    void knownProvisioningErrorIsPassedToLoginPage() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();
        OAuth2AuthenticationException exception =
                new OAuth2AuthenticationException(
                        new OAuth2Error(OAuth2UserProvisioningService.NOT_INVITED_ERROR));

        handler.onAuthenticationFailure(new MockHttpServletRequest(), response, exception);

        assertThat(response.getRedirectedUrl())
                .isEqualTo(WEB_BASE_URL + "/login?error=not_invited");
    }

    @Test
    void otherFailuresUseGenericError() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();

        handler.onAuthenticationFailure(
                new MockHttpServletRequest(), response, new BadCredentialsException("boom"));

        assertThat(response.getRedirectedUrl())
                .isEqualTo(WEB_BASE_URL + "/login?error=google_failed");
    }

    private static TestingAuthenticationToken googleAuthentication() {
        OidcIdToken idToken =
                new OidcIdToken(
                        "token-value",
                        Instant.now(),
                        Instant.now().plusSeconds(60),
                        Map.of("sub", "google-subject-1", "email", EMAIL));

        return new TestingAuthenticationToken(new DefaultOidcUser(List.of(), idToken), null);
    }
}
