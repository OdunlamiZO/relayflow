"use client";

// Docs: docs/codebase-components.md#memberslist
import { useState } from "react";

import { ConfirmModal } from "@/components/common/ConfirmModal";
import { IconButton } from "@/components/common/IconButton";
import { LoadingButton } from "@/components/common/LoadingButton";
import { Select } from "@/components/common/Select";
import { Spinner } from "@/components/common/Spinner";
import { useCreateInvite } from "@/hooks/use-create-invite";
import { useGenerateMemberPasswordReset } from "@/hooks/use-generate-member-password-reset";
import { useRemoveMember } from "@/hooks/use-remove-member";
import { useRevokeInvite } from "@/hooks/use-revoke-invite";
import { useUpdateMember } from "@/hooks/use-update-member";
import { useWorkspaceInvites } from "@/hooks/use-workspace-invites";
import { useWorkspaceMembers } from "@/hooks/use-workspace-members";
import { errorMessage } from "@/lib/error-message";
import {
  type WorkspaceInvite,
  type WorkspaceMember,
  type WorkspacePermission,
  type WorkspaceRole,
} from "@/lib/messaging-api";
import { canManageWorkspace } from "@/lib/workspace-role";

type Props = {
  workspaceId: string;
  currentUserId?: string;
};

type PermissionRow = {
  key: WorkspacePermission;
  label: string;
};

type PermissionGroup = {
  section: string;
  icon: string;
  rows: PermissionRow[];
};

const PERMISSION_GROUPS: PermissionGroup[] = [
  {
    section: "Inbox",
    icon: "inbox",
    rows: [{ key: "INBOX", label: "View conversations and send messages" }],
  },
  {
    section: "Contacts",
    icon: "contacts",
    rows: [
      { key: "CONTACTS_DELETE", label: "Delete and merge contacts" },
      {
        key: "CONTACT_FIELDS_WRITE",
        label: "Define and edit contact fields",
      },
    ],
  },
  {
    section: "Workflows",
    icon: "account_tree",
    rows: [
      { key: "WORKFLOWS_WRITE", label: "Create, edit and toggle workflows" },
      { key: "WORKFLOWS_DELETE", label: "Delete workflows" },
    ],
  },
  {
    section: "Channels",
    icon: "hub",
    rows: [
      { key: "CHANNELS_WRITE", label: "View and connect channels" },
      { key: "CHANNELS_DELETE", label: "Disconnect channels" },
    ],
  },
  {
    section: "Integrations",
    icon: "api",
    rows: [
      { key: "API_KEYS_WRITE", label: "Manage API keys" },
      { key: "WEBHOOKS_WRITE", label: "Configure webhooks" },
      { key: "SECRETS_WRITE", label: "Manage workflow secrets" },
    ],
  },
  {
    section: "AI Agent",
    icon: "smart_toy",
    rows: [{ key: "AI_AGENT_WRITE", label: "Configure AI agent" }],
  },
];

// Maps each dependent permission to the prerequisite it requires.
const PREREQUISITES: Partial<Record<WorkspacePermission, WorkspacePermission>> =
  {
    WORKFLOWS_DELETE: "WORKFLOWS_WRITE",
    CHANNELS_DELETE: "CHANNELS_WRITE",
  };

function applyPermissionToggle(
  previous: Set<WorkspacePermission>,
  permission: WorkspacePermission
): Set<WorkspacePermission> {
  const next = new Set(previous);

  if (next.has(permission)) {
    next.delete(permission);
    for (const [dependency, prerequisite] of Object.entries(PREREQUISITES) as [
      WorkspacePermission,
      WorkspacePermission,
    ][]) {
      if (prerequisite === permission) next.delete(dependency);
    }
  } else {
    next.add(permission);
    const prerequisite = PREREQUISITES[permission];
    if (prerequisite) next.add(prerequisite);
  }

  return next;
}

const ROLE_LABELS: Record<WorkspaceRole, string> = {
  ADMINISTRATOR: "Administrator",
  MANAGER: "Manager",
  MEMBER: "Member",
};

const ASSIGNABLE_ROLES = (["MANAGER", "MEMBER"] as const).map((role) => ({
  value: role,
  label: ROLE_LABELS[role],
}));

const ALL_PERMISSION_LABELS: Record<WorkspacePermission, string> = {
  INBOX: "Inbox",
  CONTACTS_DELETE: "Delete contacts",
  CONTACT_FIELDS_WRITE: "Define and edit contact fields",
  WORKFLOWS_WRITE: "Edit workflows",
  WORKFLOWS_DELETE: "Delete workflows",
  CHANNELS_WRITE: "Connect channels",
  CHANNELS_DELETE: "Disconnect channels",
  API_KEYS_WRITE: "Manage API keys",
  WEBHOOKS_WRITE: "Configure webhooks",
  SECRETS_WRITE: "Manage workflow secrets",
  AI_AGENT_WRITE: "Configure AI agent",
};

function getInitials(displayName: string | null, email: string | null): string {
  const source = displayName ?? email ?? "?";
  const parts = source.split(/[\s@.]+/).filter(Boolean);

  if (parts.length >= 2) {
    return (parts[0][0] + parts[1][0]).toUpperCase();
  }

  return source.slice(0, 2).toUpperCase();
}

export function MembersList({ workspaceId, currentUserId }: Props) {
  const {
    data: members,
    isLoading: membersLoading,
    isError: membersError,
  } = useWorkspaceMembers(workspaceId);

  const currentMember = members?.find(
    (member) => member.userId === currentUserId
  );
  const canManageMembers = canManageWorkspace(currentMember);

  const { data: invites, isLoading: invitesLoading } = useWorkspaceInvites(
    workspaceId,
    canManageMembers
  );

  const [email, setEmail] = useState("");
  const [invitePermissions, setInvitePermissions] = useState<
    Set<WorkspacePermission>
  >(new Set(["INBOX"]));
  const [inviteError, setInviteError] = useState<string | null>(null);

  const { mutate: createInvite, isPending: isInviting } =
    useCreateInvite(workspaceId);

  function toggleInvitePermission(permission: WorkspacePermission) {
    setInvitePermissions((previous) =>
      applyPermissionToggle(previous, permission)
    );
  }

  function handleInvite(event: React.FormEvent) {
    event.preventDefault();

    const trimmed = email.trim();

    if (!trimmed) {
      return;
    }

    setInviteError(null);

    createInvite(
      { email: trimmed, permissions: Array.from(invitePermissions) },
      {
        onSuccess: () => {
          setEmail("");
          setInvitePermissions(new Set(["INBOX"]));
        },
        onError: (error) => setInviteError(errorMessage(error)),
      }
    );
  }

  return (
    <div className="mx-auto max-w-2xl px-6 py-8 sm:px-8">
      <div className="mb-8">
        <h1 className="text-xl font-bold text-primary">Members</h1>
        <p className="mt-1.5 text-sm text-neutral-500">
          {canManageMembers
            ? "Invite team members and control what each person can do in this workspace."
            : "View everyone who has access to this workspace."}
        </p>
      </div>

      {canManageMembers && (
        <section className="mb-8">
          <h2 className="mb-3 text-xs font-semibold uppercase tracking-wide text-neutral-400">
            Invite member
          </h2>

          <form
            onSubmit={handleInvite}
            className="rounded-xl border border-neutral-200 bg-neutral-100 p-5"
          >
            <div className="mb-4">
              <label
                htmlFor="invite-email"
                className="mb-1.5 block text-xs font-medium text-neutral-600"
              >
                Email address
              </label>
              <input
                id="invite-email"
                type="email"
                value={email}
                onChange={(event) => setEmail(event.target.value)}
                placeholder="colleague@example.com"
                required
                disabled={isInviting}
                className="w-full rounded-lg border border-neutral-300 bg-neutral-100 px-3 py-2 text-sm text-neutral-800 placeholder-neutral-400 focus:border-secondary focus:outline-none focus:ring-2 focus:ring-secondary/20 disabled:opacity-50"
              />
            </div>

            <div className="mb-5">
              <p className="mb-2 text-xs font-medium text-neutral-600">
                Permissions
              </p>

              <PermissionEditor
                checked={invitePermissions}
                onChange={toggleInvitePermission}
              />
            </div>

            {inviteError && (
              <p className="mb-3 text-sm text-red-text">{inviteError}</p>
            )}

            <LoadingButton
              type="submit"
              isLoading={isInviting}
              disabled={!email.trim()}
              className="w-full rounded-lg bg-secondary px-4 py-2.5 text-sm font-semibold text-neutral-100 transition-colors hover:bg-secondary-dark disabled:cursor-not-allowed disabled:opacity-50 sm:w-auto"
            >
              Send invite
            </LoadingButton>
          </form>
        </section>
      )}

      {canManageMembers &&
        (invitesLoading || (invites && invites.length > 0)) && (
          <section className="mb-8">
            <h2 className="mb-3 text-xs font-semibold uppercase tracking-wide text-neutral-400">
              Pending invites
            </h2>

            {invitesLoading ? (
              <div className="flex justify-center py-4">
                <Spinner size="sm" />
              </div>
            ) : (
              <ul className="flex flex-col gap-2">
                {invites!.map((invite) => (
                  <InviteRow
                    key={invite.id}
                    invite={invite}
                    workspaceId={workspaceId}
                  />
                ))}
              </ul>
            )}
          </section>
        )}

      <section>
        <h2 className="mb-3 text-xs font-semibold uppercase tracking-wide text-neutral-400">
          Current members
        </h2>

        {membersLoading && (
          <div className="flex justify-center py-8">
            <Spinner />
          </div>
        )}

        {membersError && (
          <p className="text-sm text-red-text">Failed to load members.</p>
        )}

        {!membersLoading && !membersError && members && (
          <ul className="flex flex-col gap-2">
            {members.map((member) => (
              <MemberRow
                key={member.id}
                member={member}
                workspaceId={workspaceId}
                isCurrentUser={member.userId === currentUserId}
                viewerCanManage={canManageMembers}
                viewerIsAdministrator={currentMember?.role === "ADMINISTRATOR"}
              />
            ))}
          </ul>
        )}
      </section>
    </div>
  );
}

function InviteRow({
  invite,
  workspaceId,
}: {
  invite: WorkspaceInvite;
  workspaceId: string;
}) {
  const [confirmRevoke, setConfirmRevoke] = useState(false);
  const { mutate: revoke, isPending: isRevoking } =
    useRevokeInvite(workspaceId);

  return (
    <>
      <li className="flex items-center gap-3 rounded-xl border border-dashed border-neutral-300 bg-neutral-50 px-4 py-3">
        <div className="flex h-8 w-8 flex-shrink-0 items-center justify-center rounded-full bg-neutral-200 text-neutral-500">
          <span
            className="material-symbols-rounded text-[16px] leading-none"
            aria-hidden="true"
          >
            mail
          </span>
        </div>

        <div className="min-w-0 flex-1">
          <p className="truncate text-sm font-medium text-neutral-800">
            {invite.email}
          </p>
          <p className="text-xs text-neutral-500">
            Invited by {invite.inviterName} · pending acceptance
          </p>
        </div>

        <IconButton
          icon="close"
          label="Revoke invite"
          onClick={() => setConfirmRevoke(true)}
          disabled={isRevoking}
          destructive
        />
      </li>

      {confirmRevoke && (
        <ConfirmModal
          title="Revoke invite?"
          description={`${invite.email} will no longer be able to use this invite link.`}
          confirmLabel="Revoke"
          destructive
          isPending={isRevoking}
          onConfirm={() =>
            revoke(invite.id, { onSettled: () => setConfirmRevoke(false) })
          }
          onCancel={() => setConfirmRevoke(false)}
        />
      )}
    </>
  );
}

function MemberRow({
  member,
  workspaceId,
  isCurrentUser,
  viewerCanManage,
  viewerIsAdministrator,
}: {
  member: WorkspaceMember;
  workspaceId: string;
  isCurrentUser: boolean;
  viewerCanManage: boolean;
  viewerIsAdministrator: boolean;
}) {
  const [expanded, setExpanded] = useState(false);
  const [pendingPermissions, setPendingPermissions] = useState<
    Set<WorkspacePermission>
  >(new Set(member.permissions));
  const [pendingRole, setPendingRole] = useState(member.role);
  const [confirmRemove, setConfirmRemove] = useState(false);

  const { mutate: updateMember, isPending: isSaving } =
    useUpdateMember(workspaceId);
  const { mutate: removeMember, isPending: isRemoving } =
    useRemoveMember(workspaceId);
  const { mutate: generatePasswordReset, isPending: isGeneratingReset } =
    useGenerateMemberPasswordReset(workspaceId);

  const isAdministrator = member.role === "ADMINISTRATOR";
  const canEdit =
    !isAdministrator &&
    (viewerIsAdministrator || (viewerCanManage && member.role === "MEMBER"));

  function togglePermission(permission: WorkspacePermission) {
    setPendingPermissions((previous) =>
      applyPermissionToggle(previous, permission)
    );
  }

  function handleSave() {
    updateMember(
      {
        memberId: member.id,
        request: {
          role: pendingRole,
          permissions: Array.from(pendingPermissions),
        },
      },
      { onSuccess: () => setExpanded(false) }
    );
  }

  function handleCancel() {
    setPendingPermissions(new Set(member.permissions));
    setPendingRole(member.role);
    setExpanded(false);
  }

  return (
    <>
      <li className="overflow-hidden rounded-xl border border-neutral-200 bg-neutral-100">
        <div className="flex items-center gap-3 p-4">
          <div className="flex h-9 w-9 flex-shrink-0 items-center justify-center rounded-full bg-secondary/10 text-sm font-semibold text-secondary">
            {member.avatarUrl ? (
              // eslint-disable-next-line @next/next/no-img-element
              <img
                src={member.avatarUrl}
                alt=""
                className="h-9 w-9 rounded-full object-cover"
              />
            ) : (
              getInitials(member.displayName, member.email)
            )}
          </div>

          <div className="min-w-0 flex-1">
            <p className="truncate text-sm font-semibold text-primary">
              {member.displayName ?? member.email ?? "Unknown"}
              {isCurrentUser && (
                <span className="ml-1.5 text-xs font-normal text-neutral-400">
                  (you)
                </span>
              )}
            </p>
            {member.displayName && (
              <p className="truncate text-xs text-neutral-500">
                {member.email}
              </p>
            )}
          </div>

          <span
            className={`flex-shrink-0 rounded-full px-2.5 py-0.5 text-xs font-medium ${
              canManageWorkspace(member)
                ? "bg-purple-bg text-purple-text"
                : "bg-neutral-100 text-neutral-500"
            }`}
          >
            {ROLE_LABELS[member.role]}
          </span>

          {canEdit && (
            <IconButton
              icon={expanded ? "expand_less" : "tune"}
              label={
                viewerIsAdministrator
                  ? "Edit role and permissions"
                  : "Edit permissions"
              }
              onClick={() => {
                setPendingPermissions(new Set(member.permissions));
                setPendingRole(member.role);
                setExpanded((previous) => !previous);
              }}
            />
          )}

          {viewerCanManage && !isAdministrator && (
            <IconButton
              icon="password"
              label="Send password reset link"
              onClick={() => generatePasswordReset(member.id)}
              disabled={isGeneratingReset}
            />
          )}

          {canEdit && (
            <IconButton
              icon="person_remove"
              label="Remove member"
              onClick={() => setConfirmRemove(true)}
              destructive
            />
          )}
        </div>

        {viewerCanManage &&
          member.role === "MEMBER" &&
          !expanded &&
          member.permissions.length > 0 && (
            <div className="flex flex-wrap gap-1.5 border-t border-neutral-100 px-4 py-2.5">
              {member.permissions.map((permission) => (
                <span
                  key={permission}
                  className="rounded-full bg-neutral-100 px-2 py-0.5 text-[11px] font-medium text-neutral-600"
                >
                  {ALL_PERMISSION_LABELS[permission] ?? permission}
                </span>
              ))}
            </div>
          )}

        {canEdit && expanded && (
          <div className="border-t border-neutral-100 px-4 pb-4 pt-3">
            {viewerIsAdministrator && (
              <div className="mb-4">
                <p className="mb-2 text-xs font-medium text-neutral-600">
                  Role
                </p>
                <Select
                  value={pendingRole}
                  onChange={(role) => setPendingRole(role as WorkspaceRole)}
                  options={ASSIGNABLE_ROLES}
                />
              </div>
            )}

            {pendingRole === "MANAGER" ? (
              <p className="mb-4 text-sm text-neutral-500">
                Managers can do everything in this workspace except add or
                remove other managers.
              </p>
            ) : (
              <div className="mb-4">
                <p className="mb-2 text-xs font-medium text-neutral-600">
                  Permissions
                </p>
                <PermissionEditor
                  checked={pendingPermissions}
                  onChange={togglePermission}
                />
              </div>
            )}

            <div className="flex items-center gap-2">
              <LoadingButton
                type="button"
                onClick={handleSave}
                isLoading={isSaving}
                className="rounded-lg bg-secondary px-3 py-1.5 text-sm font-semibold text-neutral-100 transition-colors hover:bg-secondary-dark disabled:opacity-50"
              >
                Save
              </LoadingButton>

              <button
                type="button"
                onClick={handleCancel}
                disabled={isSaving}
                className="rounded-lg px-3 py-1.5 text-sm font-medium text-neutral-500 transition-colors hover:bg-neutral-100 hover:text-neutral-700 disabled:opacity-50"
              >
                Cancel
              </button>
            </div>
          </div>
        )}
      </li>

      {confirmRemove && (
        <ConfirmModal
          title="Remove member?"
          description={`${member.displayName ?? member.email ?? "This member"} will lose access to the workspace immediately.`}
          confirmLabel="Remove"
          destructive
          isPending={isRemoving}
          onConfirm={() =>
            removeMember(member.id, {
              onSettled: () => setConfirmRemove(false),
            })
          }
          onCancel={() => setConfirmRemove(false)}
        />
      )}
    </>
  );
}

function PermissionEditor({
  checked,
  onChange,
}: {
  checked: Set<WorkspacePermission>;
  onChange: (permission: WorkspacePermission) => void;
}) {
  return (
    <div className="flex flex-col gap-2">
      {PERMISSION_GROUPS.map((group) => (
        <div
          key={group.section}
          className="overflow-hidden rounded-xl border border-neutral-200 bg-neutral-100"
        >
          <div className="flex items-center gap-2 border-b border-neutral-100 bg-neutral-50 px-3.5 py-2">
            <span
              className="material-symbols-rounded text-[15px] text-neutral-400"
              aria-hidden="true"
            >
              {group.icon}
            </span>
            <span className="text-[11px] font-semibold uppercase tracking-wide text-neutral-400">
              {group.section}
            </span>
          </div>

          {group.rows.map((row, index) => {
            const isChecked = checked.has(row.key);
            const isLast = index === group.rows.length - 1;

            // A prerequisite is locked on while its dependent is checked.
            const isLocked = Object.entries(PREREQUISITES).some(
              ([dependency, prerequisite]) =>
                prerequisite === row.key &&
                checked.has(dependency as WorkspacePermission)
            );

            return (
              <button
                key={row.key}
                type="button"
                role="checkbox"
                aria-checked={isChecked}
                disabled={isLocked}
                onClick={() => !isLocked && onChange(row.key)}
                className={`flex w-full items-center gap-3 px-3.5 py-3 text-left transition-colors ${
                  !isLast ? "border-b border-neutral-100" : ""
                } ${
                  isLocked
                    ? "cursor-not-allowed bg-secondary/5"
                    : isChecked
                      ? "bg-secondary/5 hover:bg-secondary/10"
                      : "hover:bg-neutral-200"
                }`}
              >
                <span
                  className={`flex-1 text-sm transition-colors ${
                    isChecked || isLocked
                      ? "font-medium text-secondary"
                      : "text-neutral-700"
                  }`}
                >
                  {row.label}
                </span>

                {isLocked ? (
                  <span
                    className="material-symbols-rounded flex-shrink-0 text-[16px] text-secondary/60"
                    aria-label="Required by another permission"
                  >
                    lock
                  </span>
                ) : (
                  <div
                    className={`relative flex h-[22px] w-[38px] flex-shrink-0 items-center rounded-full transition-colors ${
                      isChecked ? "bg-secondary" : "bg-neutral-200"
                    }`}
                    aria-hidden="true"
                  >
                    <div
                      className={`absolute h-[16px] w-[16px] rounded-full bg-neutral-100 shadow-sm transition-transform ${
                        isChecked ? "translate-x-[18px]" : "translate-x-[3px]"
                      }`}
                    />
                  </div>
                )}
              </button>
            );
          })}
        </div>
      ))}
    </div>
  );
}
