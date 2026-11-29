package io.odunlamizo.relayflow.authentication;

// Docs: docs/codebase-components.md#oauth2userprovisioningservice

import static net.logstash.logback.argument.StructuredArguments.kv;

import io.odunlamizo.relayflow.authentication.domain.AuthenticationProvider;
import io.odunlamizo.relayflow.authentication.domain.User;
import io.odunlamizo.relayflow.authentication.domain.UserIdentity;
import io.odunlamizo.relayflow.authentication.domain.UserPreferences;
import io.odunlamizo.relayflow.authentication.repository.UserIdentityRepository;
import io.odunlamizo.relayflow.authentication.repository.UserPreferencesRepository;
import io.odunlamizo.relayflow.authentication.repository.UserRepository;
import io.odunlamizo.relayflow.workspace.WorkspaceInviteService;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OAuth2UserProvisioningService extends OidcUserService {

    public static final String NOT_INVITED_ERROR = "not_invited";

    public static final String EMAIL_NOT_VERIFIED_ERROR = "email_not_verified";

    private static final Logger log = LoggerFactory.getLogger(OAuth2UserProvisioningService.class);

    private final UserRepository userRepository;

    private final UserIdentityRepository identityRepository;

    private final UserPreferencesRepository preferencesRepository;

    private final WorkspaceInviteService workspaceInviteService;

    public OAuth2UserProvisioningService(
            UserRepository userRepository,
            UserIdentityRepository identityRepository,
            UserPreferencesRepository preferencesRepository,
            WorkspaceInviteService workspaceInviteService) {
        this.userRepository = userRepository;
        this.identityRepository = identityRepository;
        this.preferencesRepository = preferencesRepository;
        this.workspaceInviteService = workspaceInviteService;
    }

    @Override
    @Transactional
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        OidcUser oidcUser = super.loadUser(userRequest);

        if ("google".equals(userRequest.getClientRegistration().getRegistrationId())) {
            provisionGoogleUser(oidcUser);
        }

        return oidcUser;
    }

    void provisionGoogleUser(OidcUser oidcUser) {
        String subject = oidcUser.getSubject();
        String email = oidcUser.getEmail();

        if (email == null || !Boolean.TRUE.equals(oidcUser.getEmailVerified())) {
            throw rejection(EMAIL_NOT_VERIFIED_ERROR, "Google account email is not verified");
        }

        User user =
                identityRepository
                        .findByProviderAndProviderSubject(AuthenticationProvider.GOOGLE, subject)
                        .map(UserIdentity::getUser)
                        .or(() -> linkExistingUser(email, subject))
                        .orElseGet(() -> createInvitedUser(email, subject));

        user.setEmail(email);

        if (user.getDisplayName() == null) {
            user.setDisplayName(oidcUser.getFullName());
        }

        if (user.getAvatarUrl() == null) {
            user.setAvatarUrl(oidcUser.getPicture());
        }

        userRepository.save(user);
    }

    private Optional<User> linkExistingUser(String email, String subject) {
        return userRepository
                .findByEmailIgnoreCase(email)
                .map(
                        existingUser -> {
                            saveGoogleIdentity(existingUser, subject);

                            log.info(
                                    "Google login linked to existing user {}",
                                    kv("userId", existingUser.getId()));

                            return existingUser;
                        });
    }

    private User createInvitedUser(String email, String subject) {
        if (!workspaceInviteService.hasPendingInvite(email)) {
            log.info("Google login rejected for uninvited email");

            throw rejection(NOT_INVITED_ERROR, "No account or pending invite for this email");
        }

        User newUser = new User();
        newUser.setEmail(email);
        userRepository.save(newUser);

        UserPreferences preferences = new UserPreferences();
        preferences.setUser(newUser);
        preferencesRepository.save(preferences);

        saveGoogleIdentity(newUser, subject);

        workspaceInviteService.acceptPendingInvites(newUser);

        log.info("Google user provisioned from invite {}", kv("userId", newUser.getId()));

        return newUser;
    }

    private void saveGoogleIdentity(User user, String subject) {
        UserIdentity identity = new UserIdentity();
        identity.setUser(user);
        identity.setProvider(AuthenticationProvider.GOOGLE);
        identity.setProviderSubject(subject);
        identity.setVerified(true);
        identityRepository.save(identity);
    }

    private static OAuth2AuthenticationException rejection(String code, String description) {
        return new OAuth2AuthenticationException(new OAuth2Error(code, description, null));
    }
}
