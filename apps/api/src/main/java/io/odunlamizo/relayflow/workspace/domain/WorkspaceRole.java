package io.odunlamizo.relayflow.workspace.domain;

// Docs: docs/codebase-components.md#workspacerole

public enum WorkspaceRole {
    ADMINISTRATOR,

    MANAGER,

    MEMBER;

    public boolean canManageWorkspace() {
        return this == ADMINISTRATOR || this == MANAGER;
    }
}
