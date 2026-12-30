package io.odunlamizo.relayflow.workspace.domain;

// Docs: docs/codebase-components.md#workspacerole

public enum WorkspaceRole {
    /** Only the system owner, in every workspace. */
    OWNER,

    ADMIN,

    MEMBER;

    public boolean canManageWorkspace() {
        return this == OWNER || this == ADMIN;
    }
}
