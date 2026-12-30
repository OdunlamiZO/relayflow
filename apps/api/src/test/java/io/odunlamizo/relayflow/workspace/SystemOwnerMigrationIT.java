package io.odunlamizo.relayflow.workspace;

// Docs: docs/codebase-components.md#backend-tests

import static org.assertj.core.api.Assertions.assertThat;

import io.odunlamizo.relayflow.support.ApplicationIntegrationTest;
import io.odunlamizo.relayflow.workspace.domain.WorkspacePermission;
import java.util.UUID;
import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** Runs V19 on its own schema, over data from before there was a system owner. */
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class SystemOwnerMigrationIT extends ApplicationIntegrationTest {

    private static final String SCHEMA = "system_owner_migration";

    @Autowired private DataSource dataSource;

    @AfterEach
    void dropSchema() {
        jdbc.execute("drop schema if exists " + SCHEMA + " cascade");
    }

    @Test
    void oldestWorkspaceOwnerTakesEveryWorkspace() {
        migrate("18");
        UUID laterOwner = insertUser(3);
        UUID firstOwner = insertUser(2);
        UUID first = insertWorkspace(2, false);
        UUID second = insertWorkspace(1, false);
        UUID deleted = insertWorkspace(3, true);
        insertOwner(first, firstOwner);
        insertOwner(second, laterOwner);
        insertOwner(deleted, laterOwner);

        migrate("19");

        assertThat(systemOwner()).isEqualTo(firstOwner);
        assertThat(role(first, firstOwner)).isEqualTo("OWNER");
        assertThat(role(second, firstOwner)).isEqualTo("OWNER");
        assertThat(role(second, laterOwner)).isEqualTo("MEMBER");
        assertThat(
                        jdbc.queryForObject(
                                "select count(*) from "
                                        + SCHEMA
                                        + ".workspace_member_permissions p join "
                                        + SCHEMA
                                        + ".workspace_members m on m.id = p.workspace_member_id"
                                        + " where m.workspace_id = ? and m.user_id = ?",
                                Integer.class,
                                second,
                                laterOwner))
                .isEqualTo(WorkspacePermission.values().length);
    }

    @Test
    void oldestAccountIsChosenWhenThereAreNoWorkspaces() {
        migrate("18");
        insertUser(1);
        UUID oldest = insertUser(2);

        migrate("19");

        assertThat(systemOwner()).isEqualTo(oldest);
    }

    private void migrate(String version) {
        Flyway.configure().dataSource(dataSource).schemas(SCHEMA).target(version).load().migrate();
    }

    private UUID insertUser(int daysOld) {
        UUID id = UUID.randomUUID();
        jdbc.update(
                "insert into "
                        + SCHEMA
                        + ".users (id, email, created_at)"
                        + " values (?, ?, now() - make_interval(days => ?))",
                id,
                id + "@example.com",
                daysOld);

        return id;
    }

    private UUID insertWorkspace(int daysOld, boolean deleted) {
        UUID id = UUID.randomUUID();
        jdbc.update(
                "insert into "
                        + SCHEMA
                        + ".workspaces (id, name, created_at, deleted_at)"
                        + " values (?, 'Workspace', now() - make_interval(days => ?),"
                        + " case when ? then now() end)",
                id,
                daysOld,
                deleted);

        return id;
    }

    private void insertOwner(UUID workspaceId, UUID userId) {
        jdbc.update(
                "insert into "
                        + SCHEMA
                        + ".workspace_members (workspace_id, user_id, role)"
                        + " values (?, ?, 'OWNER')",
                workspaceId,
                userId);
    }

    private UUID systemOwner() {
        return jdbc.queryForObject(
                "select id from " + SCHEMA + ".users where system_owner", UUID.class);
    }

    private String role(UUID workspaceId, UUID userId) {
        return jdbc.queryForObject(
                "select role from "
                        + SCHEMA
                        + ".workspace_members where workspace_id = ? and user_id = ?",
                String.class,
                workspaceId,
                userId);
    }
}
