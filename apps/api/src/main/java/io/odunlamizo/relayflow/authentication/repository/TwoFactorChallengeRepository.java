package io.odunlamizo.relayflow.authentication.repository;

// Docs: docs/codebase-components.md#authentication-satellite-repositories

import io.odunlamizo.relayflow.authentication.domain.TwoFactorChallenge;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TwoFactorChallengeRepository extends JpaRepository<TwoFactorChallenge, UUID> {

    Optional<TwoFactorChallenge> findByToken(String token);

    @Modifying
    @Query(
            "update TwoFactorChallenge c set c.attempts = c.attempts + 1"
                    + " where c.id = :id and c.attempts < :maxAttempts")
    int recordAttempt(@Param("id") UUID id, @Param("maxAttempts") int maxAttempts);
}
