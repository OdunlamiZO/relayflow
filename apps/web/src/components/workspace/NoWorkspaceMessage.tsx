// Docs: docs/codebase-components.md#noworkspacemessage
export function NoWorkspaceMessage() {
  return (
    <div className="flex h-full items-center justify-center px-4">
      <div className="w-full max-w-sm text-center">
        <h1 className="m-0 text-xl font-bold text-primary">
          You&apos;re not in a workspace
        </h1>

        <p className="mt-2 text-sm text-neutral-600">
          Ask the RelayFlow owner to invite you to one.
        </p>
      </div>
    </div>
  );
}
