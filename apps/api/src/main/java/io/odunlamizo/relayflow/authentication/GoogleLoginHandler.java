package io.odunlamizo.relayflow.authentication;

// Docs: docs/codebase-components.md#googleloginhandler

import io.odunlamizo.relayflow.authentication.domain.User;
import io.odunlamizo.relayflow.authentication.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Optional;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class GoogleLoginHandler
        implements AuthenticationSuccessHandler, AuthenticationFailureHandler {

    private static final String GENERIC_ERROR = "google_failed";

    private static final Set<String> KNOWN_ERRORS =
            Set.of(
                    OAuth2UserProvisioningService.NOT_INVITED_ERROR,
                    OAuth2UserProvisioningService.EMAIL_NOT_VERIFIED_ERROR);

    private final UserRepository userRepository;

    private final TwoFactorChallengeService twoFactorChallengeService;

    private final String webBaseUrl;

    public GoogleLoginHandler(
            UserRepository userRepository,
            TwoFactorChallengeService twoFactorChallengeService,
            @Value("${relayflow.web.base-url:http://localhost:3000}") String webBaseUrl) {
        this.userRepository = userRepository;
        this.twoFactorChallengeService = twoFactorChallengeService;
        this.webBaseUrl = webBaseUrl;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request, HttpServletResponse response, Authentication authentication)
            throws IOException {
        Optional<User> user = findUser(authentication);

        if (user.isPresent() && twoFactorChallengeService.hasTwoFactorEnabled(user.get())) {
            String challengeToken = twoFactorChallengeService.issueChallenge(user.get());
            invalidateSession(request);

            response.sendRedirect(loginUrl("challenge", challengeToken));

            return;
        }

        response.sendRedirect(webBaseUrl);
    }

    @Override
    public void onAuthenticationFailure(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException exception)
            throws IOException {
        String errorCode = GENERIC_ERROR;

        if (exception instanceof OAuth2AuthenticationException oauthException
                && KNOWN_ERRORS.contains(oauthException.getError().getErrorCode())) {
            errorCode = oauthException.getError().getErrorCode();
        }

        response.sendRedirect(loginUrl("error", errorCode));
    }

    private Optional<User> findUser(Authentication authentication) {
        if (!(authentication.getPrincipal() instanceof OidcUser oidcUser)) {
            return Optional.empty();
        }

        return userRepository.findByEmail(oidcUser.getEmail());
    }

    private String loginUrl(String parameterName, String parameterValue) {
        return UriComponentsBuilder.fromHttpUrl(webBaseUrl)
                .path("/login")
                .queryParam(parameterName, parameterValue)
                .toUriString();
    }

    private static void invalidateSession(HttpServletRequest request) {
        HttpSession session = request.getSession(false);

        if (session != null) {
            session.invalidate();
        }

        SecurityContextHolder.clearContext();
    }
}
