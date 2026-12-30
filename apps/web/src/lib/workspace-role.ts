// Docs: docs/codebase-components.md#workspace-rolets
import { type WorkspaceMember } from "@/lib/messaging-api";

/** True for admins and the owner, who don't need individual permissions. */
export function isAdmin(member: WorkspaceMember | null | undefined): boolean {
  return member?.role === "ADMIN" || member?.role === "OWNER";
}
