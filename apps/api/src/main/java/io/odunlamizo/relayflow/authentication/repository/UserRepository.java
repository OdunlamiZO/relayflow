package io.odunlamizo.relayflow.authentication.repository;

// Docs: docs/codebase-components.md#userrepository

import io.odunlamizo.relayflow.authentication.domain.User;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, UUID> {

    @Query("SELECT u FROM User u WHERE LOWER(u.email) = LOWER(TRIM(:email))")
    Optional<User> findByEmail(@Param("email") String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from User u where u.id = :id and u.administrator = true")
    Optional<User> lockAdministrator(@Param("id") UUID id);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update User u set u.administrator = false where u.id = :id and u.administrator = true")
    int revokeAdministratorRole(@Param("id") UUID id);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("update User u set u.administrator = true where u.id = :id")
    int grantAdministratorRole(@Param("id") UUID id);
}
