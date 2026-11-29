package io.odunlamizo.relayflow.authentication;

// Docs: docs/codebase-components.md#backend-tests

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.odunlamizo.relayflow.authentication.domain.AuthenticationProvider;
import io.odunlamizo.relayflow.authentication.domain.User;
import io.odunlamizo.relayflow.authentication.domain.UserIdentity;
import io.odunlamizo.relayflow.authentication.repository.UserIdentityRepository;
import io.odunlamizo.relayflow.authentication.repository.UserPreferencesRepository;
import io.odunlamizo.relayflow.authentication.repository.UserRepository;
import io.odunlamizo.relayflow.workspace.WorkspaceInviteService;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

@ExtendWith(MockitoExtension.class)
class OAuth2UserProvisioningServiceTest {

    private static final String SUBJECT = "google-subject-1";

    private static final String EMAIL = "person@example.com";

    @Mock private UserRepository userRepository;

    @Mock private UserIdentityRepository identityRepository;

    @Mock private UserPreferencesRepository preferencesRepository;

    @Mock private WorkspaceInviteService workspaceInviteService;

    private OAuth2UserProvisioningService service;

    @BeforeEach
    void setUp() {
        service =
                new OAuth2UserProvisioningService(
                        userRepository,
                        identityRepository,
                        preferencesRepository,
                        workspaceInviteService);
    }

    @Test
    void returningGoogleUserSignsInWithoutInviteCheck() {
        User user = user("Existing name");
        UserIdentity identity = new UserIdentity();
        identity.setUser(user);
        when(identityRepository.findByProviderAndProviderSubject(
                        AuthenticationProvider.GOOGLE, SUBJECT))
                .thenReturn(Optional.of(identity));

        service.provisionGoogleUser(googleUser(true));

        verify(userRepository).save(user);
        verify(identityRepository, never()).save(any());
        verify(workspaceInviteService, never()).hasPendingInvite(any());
        assertThat(user.getDisplayName()).isEqualTo("Existing name");
    }

    @Test
    void existingAccountWithSameEmailGetsGoogleLinked() {
        User user = user("Password user");
        when(identityRepository.findByProviderAndProviderSubject(
                        AuthenticationProvider.GOOGLE, SUBJECT))
                .thenReturn(Optional.empty());
        when(userRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.of(user));

        service.provisionGoogleUser(googleUser(true));

        ArgumentCaptor<UserIdentity> identityCaptor = ArgumentCaptor.forClass(UserIdentity.class);
        verify(identityRepository).save(identityCaptor.capture());
        assertThat(identityCaptor.getValue().getUser()).isSameAs(user);
        assertThat(identityCaptor.getValue().getProvider())
                .isEqualTo(AuthenticationProvider.GOOGLE);
        assertThat(identityCaptor.getValue().getProviderSubject()).isEqualTo(SUBJECT);
        verify(workspaceInviteService, never()).acceptPendingInvites(any());
        assertThat(user.getDisplayName()).isEqualTo("Password user");
    }

    @Test
    void invitedNewUserIsCreatedAndInvitesAccepted() {
        when(identityRepository.findByProviderAndProviderSubject(
                        AuthenticationProvider.GOOGLE, SUBJECT))
                .thenReturn(Optional.empty());
        when(userRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.empty());
        when(workspaceInviteService.hasPendingInvite(EMAIL)).thenReturn(true);
        when(workspaceInviteService.acceptPendingInvites(any())).thenReturn(List.of());

        service.provisionGoogleUser(googleUser(true));

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(workspaceInviteService).acceptPendingInvites(userCaptor.capture());
        assertThat(userCaptor.getValue().getEmail()).isEqualTo(EMAIL);
        assertThat(userCaptor.getValue().getDisplayName()).isEqualTo("Google Name");
        verify(preferencesRepository).save(any());
        verify(identityRepository).save(any());
    }

    @Test
    void uninvitedEmailIsRejected() {
        when(identityRepository.findByProviderAndProviderSubject(
                        AuthenticationProvider.GOOGLE, SUBJECT))
                .thenReturn(Optional.empty());
        when(userRepository.findByEmailIgnoreCase(EMAIL)).thenReturn(Optional.empty());
        when(workspaceInviteService.hasPendingInvite(EMAIL)).thenReturn(false);

        assertThatThrownBy(() -> service.provisionGoogleUser(googleUser(true)))
                .isInstanceOf(OAuth2AuthenticationException.class)
                .satisfies(
                        exception ->
                                assertThat(
                                                ((OAuth2AuthenticationException) exception)
                                                        .getError()
                                                        .getErrorCode())
                                        .isEqualTo(
                                                OAuth2UserProvisioningService.NOT_INVITED_ERROR));
        verify(userRepository, never()).save(any());
        verify(identityRepository, never()).save(any());
    }

    @Test
    void unverifiedGoogleEmailIsRejectedBeforeAnyLookup() {
        assertThatThrownBy(() -> service.provisionGoogleUser(googleUser(false)))
                .isInstanceOf(OAuth2AuthenticationException.class)
                .satisfies(
                        exception ->
                                assertThat(
                                                ((OAuth2AuthenticationException) exception)
                                                        .getError()
                                                        .getErrorCode())
                                        .isEqualTo(
                                                OAuth2UserProvisioningService
                                                        .EMAIL_NOT_VERIFIED_ERROR));
        verify(userRepository, never()).findByEmailIgnoreCase(any());
    }

    private static User user(String displayName) {
        User user = new User();
        user.setEmail(EMAIL);
        user.setDisplayName(displayName);

        return user;
    }

    private static OidcUser googleUser(boolean emailVerified) {
        OidcIdToken idToken =
                new OidcIdToken(
                        "token-value",
                        Instant.now(),
                        Instant.now().plusSeconds(60),
                        Map.of(
                                "sub", SUBJECT,
                                "email", EMAIL,
                                "email_verified", emailVerified,
                                "name", "Google Name",
                                "picture", "https://example.com/avatar.png"));

        return new DefaultOidcUser(List.of(), idToken);
    }
}
