// Docs: docs/codebase-components.md#memberslisttesttsx
import { render, screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it, vi } from "vitest";

import { MembersList } from "./MembersList";

const mockUpdateMember = vi.fn();

function mutation(mutate = vi.fn()) {
  return { mutate, isPending: false };
}

vi.mock("@/hooks/use-create-invite", () => ({
  useCreateInvite: () => mutation(),
}));
vi.mock("@/hooks/use-generate-member-password-reset", () => ({
  useGenerateMemberPasswordReset: () => mutation(),
}));
vi.mock("@/hooks/use-remove-member", () => ({
  useRemoveMember: () => mutation(),
}));
vi.mock("@/hooks/use-revoke-invite", () => ({
  useRevokeInvite: () => mutation(),
}));
vi.mock("@/hooks/use-update-member", () => ({
  useUpdateMember: () => mutation(mockUpdateMember),
}));
vi.mock("@/hooks/use-workspace-invites", () => ({
  useWorkspaceInvites: () => ({ data: [], isLoading: false }),
}));
vi.mock("@/hooks/use-workspace-members", () => ({
  useWorkspaceMembers: () => ({
    data: [
      member("Olivia", "ADMINISTRATOR"),
      member("Adam", "MANAGER"),
      member("Ada", "MANAGER"),
      member("Mina", "MEMBER"),
    ],
    isLoading: false,
    isError: false,
  }),
}));

function member(displayName: string, role: string) {
  return {
    id: `member-${displayName}`,
    userId: displayName,
    email: `${displayName}@example.com`,
    displayName,
    avatarUrl: null,
    role,
    permissions: ["INBOX"],
  };
}

function row(displayName: string) {
  return within(screen.getByText(displayName).closest("li")!);
}

describe("MembersList", () => {
  beforeEach(() => mockUpdateMember.mockClear());

  it("lets the administrator make a member a manager", async () => {
    render(<MembersList workspaceId="ws-1" currentUserId="Olivia" />);

    await userEvent.click(
      row("Mina").getByRole("button", { name: "Edit role and permissions" })
    );
    await userEvent.click(row("Mina").getByRole("button", { name: /^Member/ }));
    await userEvent.click(row("Mina").getByText("Manager"));
    await userEvent.click(row("Mina").getByRole("button", { name: "Save" }));

    expect(mockUpdateMember).toHaveBeenCalledWith(
      {
        memberId: "member-Mina",
        request: { role: "MANAGER", permissions: ["INBOX"] },
      },
      expect.any(Object)
    );
  });

  it("lets managers manage members but not other managers or the administrator", () => {
    render(<MembersList workspaceId="ws-1" currentUserId="Adam" />);

    expect(
      row("Mina").getByRole("button", { name: "Remove member" })
    ).toBeInTheDocument();

    for (const name of ["Ada", "Olivia"]) {
      expect(
        row(name).queryByRole("button", { name: "Remove member" })
      ).not.toBeInTheDocument();
      expect(
        row(name).queryByRole("button", { name: /^Edit/ })
      ).not.toBeInTheDocument();
    }
  });

  it("shows members no controls", () => {
    render(<MembersList workspaceId="ws-1" currentUserId="Mina" />);

    expect(screen.queryByRole("button")).not.toBeInTheDocument();
  });
});
