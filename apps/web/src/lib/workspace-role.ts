// Docs: docs/codebase-components.md#workspace-rolets
import { type WorkspaceMember } from "@/lib/messaging-api";

export function canManageWorkspace(
  member: WorkspaceMember | null | undefined
): boolean {
  return member?.role === "MANAGER" || member?.role === "ADMINISTRATOR";
}
