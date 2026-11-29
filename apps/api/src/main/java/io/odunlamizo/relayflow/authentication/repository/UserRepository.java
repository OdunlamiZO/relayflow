package io.odunlamizo.relayflow.authentication.repository;

// Docs: docs/codebase-components.md#userrepository

import io.odunlamizo.relayflow.authentication.domain.User;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, UUID> {

    @Query("SELECT u FROM User u WHERE LOWER(u.email) = LOWER(TRIM(:email))")
    Optional<User> findByEmail(@Param("email") String email);
}
