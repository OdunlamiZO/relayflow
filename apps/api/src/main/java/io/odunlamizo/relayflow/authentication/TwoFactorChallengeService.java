package io.odunlamizo.relayflow.authentication;

// Docs: docs/codebase-components.md#twofactorchallengeservice

import static net.logstash.logback.argument.StructuredArguments.kv;

import io.odunlamizo.relayflow.authentication.domain.MfaMethodType;
import io.odunlamizo.relayflow.authentication.domain.TwoFactorChallenge;
import io.odunlamizo.relayflow.authentication.domain.User;
import io.odunlamizo.relayflow.authentication.domain.UserMfaMethod;
import io.odunlamizo.relayflow.authentication.repository.TwoFactorChallengeRepository;
import io.odunlamizo.relayflow.authentication.repository.UserMfaMethodRepository;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TwoFactorChallengeService {

    private static final Logger log = LoggerFactory.getLogger(TwoFactorChallengeService.class);

    private static final Duration CHALLENGE_LIFETIME = Duration.ofMinutes(5);

    private static final int MAX_ATTEMPTS = 5;

    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserMfaMethodRepository mfaMethodRepository;

    private final TwoFactorChallengeRepository challengeRepository;

    public TwoFactorChallengeService(
            UserMfaMethodRepository mfaMethodRepository,
            TwoFactorChallengeRepository challengeRepository) {
        this.mfaMethodRepository = mfaMethodRepository;
        this.challengeRepository = challengeRepository;
    }

    @Transactional(readOnly = true)
    public boolean hasTwoFactorEnabled(User user) {
        return mfaMethodRepository
                .findByUserAndType(user, MfaMethodType.TOTP)
                .map(UserMfaMethod::isEnabled)
                .orElse(false);
    }

    @Transactional
    public String issueChallenge(User user) {
        String token = generateToken();

        TwoFactorChallenge challenge = new TwoFactorChallenge();
        challenge.setUser(user);
        challenge.setToken(token);
        challenge.setExpiresAt(Instant.now().plus(CHALLENGE_LIFETIME));
        challengeRepository.save(challenge);

        log.info("Two-factor challenge issued {}", kv("userId", user.getId()));

        return token;
    }

    /** Returns false once the challenge has used all its attempts. */
    @Transactional
    public boolean recordAttempt(TwoFactorChallenge challenge) {
        return challengeRepository.recordAttempt(challenge.getId(), MAX_ATTEMPTS) == 1;
    }

    private static String generateToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);

        return HexFormat.of().formatHex(bytes);
    }
}
