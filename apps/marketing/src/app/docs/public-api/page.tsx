// Docs: docs/codebase-components.md#public-api-docs-page-and-public-apits
import type { Metadata } from "next";

import { ApiEndpointCard, MethodBadge } from "@/components/ApiEndpointCard";
import { CopyableCodeBlock } from "@/components/CopyableCodeBlock";
import { Footer } from "@/components/Footer";
import { SiteHeader } from "@/components/SiteHeader";
import {
  EXAMPLE_API_BASE_URL,
  PUBLIC_API_PREFIX,
  loadPublicApiReference,
} from "@/lib/public-api";

export const metadata: Metadata = {
  title: "Public API — RelayFlow",
  description:
    "Send messages, broadcast to many customers, and sync contacts with RelayFlow's public API.",
};

const ERROR_CODE_DETAILS: Record<string, { status: number; meaning: string }> =
  {
    INVALID_REQUEST: {
      status: 400,
      meaning:
        "A field fails validation, the body isn't valid JSON, or a parameter has the wrong type.",
    },
    UNKNOWN_TAG: {
      status: 400,
      meaning: "The tag isn't defined in the workspace.",
    },
    INVALID_TAG_VALUE: {
      status: 400,
      meaning: "The value isn't in the tag's list of allowed values.",
    },
    MISSING_API_KEY: { status: 401, meaning: "No X-Api-Key header was sent." },
    INVALID_API_KEY: {
      status: 401,
      meaning: "The key is unknown, revoked or expired.",
    },
    ENDPOINT_NOT_FOUND: { status: 404, meaning: "No endpoint has this path." },
    CONVERSATION_NOT_FOUND: {
      status: 404,
      meaning: "No conversation with this ID in the key's workspace.",
    },
    CONTACT_NOT_FOUND: {
      status: 404,
      meaning: "No contact with this ID in the key's workspace.",
    },
    RESOURCE_NOT_FOUND: {
      status: 404,
      meaning:
        "Something else the request names doesn't exist, such as a broadcast.",
    },
    METHOD_NOT_ALLOWED: {
      status: 405,
      meaning: "The path exists but not with this HTTP method.",
    },
    CONVERSATION_LOCKED: {
      status: 409,
      meaning:
        "A workflow is handling the conversation. Try again once it finishes.",
    },
    UNSUPPORTED_MEDIA_TYPE: {
      status: 415,
      meaning: "Send the body as application/json.",
    },
    RATE_LIMITED: {
      status: 429,
      meaning:
        "Too many requests for this key. Wait for the Retry-After seconds.",
    },
    INTERNAL_ERROR: {
      status: 500,
      meaning:
        "Something went wrong in RelayFlow. The details are in the API's logs.",
    },
    CHANNEL_DELIVERY_FAILED: {
      status: 502,
      meaning:
        "Telegram or WhatsApp refused the message, for example a disconnected channel or a WhatsApp message outside the 24-hour window.",
    },
  };

const PROBLEM_EXAMPLE = {
  type: "/problems/conversation-not-found",
  title: "Conversation not found",
  status: 404,
  detail: "Conversation not found",
  instance: `${PUBLIC_API_PREFIX}/conversations/6f1c2a3e-5b8d-4c1f-9e2a-7d3b4c5e6f70`,
  code: "CONVERSATION_NOT_FOUND",
};

const QUICK_FACTS = [
  {
    icon: "link",
    title: "Base URL",
    body: (
      <>
        Your API domain followed by{" "}
        <code className="font-mono text-primary">{PUBLIC_API_PREFIX}</code>:
        <code className="mt-2 block overflow-x-auto whitespace-nowrap rounded-md border border-neutral-300 bg-neutral-200 px-2 py-1 font-mono text-[12px] text-primary">
          {EXAMPLE_API_BASE_URL + PUBLIC_API_PREFIX}
        </code>
      </>
    ),
    iconClassName: "border-blue-border bg-blue-bg text-blue-text",
  },
  {
    icon: "key",
    title: "Authentication",
    body: (
      <>
        Create a key in Settings → Integrations and send it as{" "}
        <code className="font-mono text-primary">X-Api-Key</code>. Each key
        belongs to one workspace.
      </>
    ),
    iconClassName: "border-purple-border bg-purple-bg text-purple-text",
  },
  {
    icon: "speed",
    title: "Rate limits",
    body: (
      <>
        60 requests a minute per key by default, set with{" "}
        <code className="font-mono text-primary">
          RATE_LIMIT_PUBLIC_API_LIMIT
        </code>
        . Over the limit returns{" "}
        <code className="font-mono text-primary">429</code> with Retry-After.
      </>
    ),
    iconClassName: "border-green-border bg-green-bg text-green-text",
  },
];

export default function PublicApiDocsPage() {
  const reference = loadPublicApiReference();

  return (
    <div className="min-h-screen bg-neutral-200 text-neutral-800">
      <SiteHeader wide />

      <section className="relative overflow-hidden border-b border-neutral-300 bg-neutral-100">
        <div
          className="pointer-events-none absolute inset-0 opacity-60"
          style={{
            backgroundImage:
              "radial-gradient(circle at 85% 0%, var(--color-tertiary) 0, transparent 45%), radial-gradient(circle at 10% 100%, var(--color-tertiary-light) 0, transparent 40%)",
          }}
          aria-hidden="true"
        />

        <div className="relative mx-auto max-w-7xl px-6 py-16 sm:px-8 sm:py-20">
          <span className="inline-flex items-center gap-2 rounded-full border border-blue-border bg-blue-bg px-3 py-1 text-xs font-semibold text-blue-text">
            <span
              className="material-symbols-rounded text-[14px]"
              aria-hidden="true"
            >
              api
            </span>
            Public API · v1
          </span>

          <h1 className="mt-5 max-w-3xl text-[1.9rem] font-bold leading-[1.15] tracking-tight text-primary sm:text-[2.5rem] lg:text-5xl">
            Connect your product to{" "}
            <span className="text-secondary">every conversation.</span>
          </h1>

          <p className="mt-5 max-w-2xl text-base leading-7 text-neutral-600">
            Message a customer when something happens in your system, announce
            news to thousands with one broadcast, and keep contact tags in step
            with your own records. Plain JSON over HTTPS, one key per workspace.
          </p>

          <div className="mt-10 grid gap-4 md:grid-cols-3">
            {QUICK_FACTS.map((fact) => (
              <div
                key={fact.title}
                className="rounded-xl border border-neutral-300 bg-neutral-100/80 p-5 backdrop-blur-sm"
              >
                <div
                  className={`flex h-9 w-9 items-center justify-center rounded-lg border ${fact.iconClassName}`}
                >
                  <span
                    className="material-symbols-rounded text-[17px]"
                    aria-hidden="true"
                  >
                    {fact.icon}
                  </span>
                </div>
                <h2 className="m-0 mt-4 text-sm font-semibold text-primary">
                  {fact.title}
                </h2>
                <p className="mt-1.5 text-[13px] leading-6 text-neutral-600">
                  {fact.body}
                </p>
              </div>
            ))}
          </div>
        </div>
      </section>

      <div className="mx-auto grid max-w-7xl grid-cols-1 gap-10 px-6 py-12 sm:px-8 lg:grid-cols-[220px_minmax(0,1fr)] lg:py-16">
        <nav aria-label="Public API endpoints" className="hidden lg:block">
          <div className="sticky top-24 flex max-h-[calc(100vh-7rem)] flex-col gap-6 overflow-y-auto pb-8">
            {reference.groups.map((group) => (
              <div key={group.id}>
                <a
                  href={`#${group.id}`}
                  className="text-xs font-semibold uppercase tracking-wider text-neutral-500 transition-colors hover:text-accent"
                >
                  {group.title}
                </a>
                <ul className="mt-2 flex flex-col gap-1">
                  {group.endpoints.map((endpoint) => (
                    <li key={endpoint.id}>
                      <a
                        href={`#${endpoint.id}`}
                        className="flex items-center gap-2 rounded-md px-2 py-1.5 text-neutral-600 transition-colors hover:bg-neutral-100 hover:text-primary"
                      >
                        <MethodBadge method={endpoint.method} size="small" />
                        <span className="truncate font-mono text-[11px]">
                          {endpoint.path
                            .slice(PUBLIC_API_PREFIX.length)
                            .replace(/\{[^}]+\}/g, "{id}")}
                        </span>
                      </a>
                    </li>
                  ))}
                </ul>
              </div>
            ))}

            <a
              href="#errors"
              className="text-xs font-semibold uppercase tracking-wider text-neutral-500 transition-colors hover:text-accent"
            >
              Errors
            </a>
          </div>
        </nav>

        <main className="flex min-w-0 flex-col gap-16">
          {reference.groups.map((group) => (
            <section key={group.id} id={group.id} className="scroll-mt-24">
              <h2 className="m-0 text-2xl font-bold tracking-tight text-primary">
                {group.title}
              </h2>
              {group.description && (
                <p className="mt-2 max-w-2xl text-sm leading-6 text-neutral-600">
                  {group.description}
                </p>
              )}

              <div className="mt-6 flex flex-col gap-6">
                {group.endpoints.map((endpoint) => (
                  <ApiEndpointCard key={endpoint.id} endpoint={endpoint} />
                ))}
              </div>
            </section>
          ))}

          <section id="errors" className="scroll-mt-24">
            <h2 className="m-0 text-2xl font-bold tracking-tight text-primary">
              Errors
            </h2>
            <p className="mt-2 max-w-2xl text-sm leading-6 text-neutral-600">
              Every error is{" "}
              <a
                href="https://www.rfc-editor.org/rfc/rfc9457"
                target="_blank"
                rel="noopener noreferrer"
                className="font-semibold text-accent hover:underline"
              >
                RFC 9457
              </a>{" "}
              problem details, sent as{" "}
              <code className="font-mono text-primary">
                application/problem+json
              </code>
              . Branch on <code className="font-mono text-primary">code</code>;{" "}
              <code className="font-mono text-primary">detail</code> says what
              went wrong and is safe to show.
            </p>

            <div className="mt-6 grid grid-cols-1 gap-6 xl:grid-cols-[minmax(0,1fr)_minmax(0,0.8fr)]">
              <div className="overflow-hidden rounded-2xl border border-neutral-300 bg-neutral-100">
                <table className="w-full border-collapse text-left text-[13px]">
                  <thead className="bg-neutral-200 text-xs uppercase tracking-wider text-neutral-500">
                    <tr>
                      <th className="px-4 py-3 font-semibold">Code</th>
                      <th className="px-4 py-3 font-semibold">Status</th>
                      <th className="hidden px-4 py-3 font-semibold sm:table-cell">
                        Meaning
                      </th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-neutral-300">
                    {reference.errorCodes.map((code) => (
                      <tr key={code} className="align-top">
                        <td className="px-4 py-3">
                          <code className="font-mono text-[12px] font-semibold text-primary">
                            {code}
                          </code>
                          <p className="m-0 mt-1 leading-6 text-neutral-600 sm:hidden">
                            {ERROR_CODE_DETAILS[code]?.meaning}
                          </p>
                        </td>
                        <td className="px-4 py-3 font-mono text-neutral-700">
                          {ERROR_CODE_DETAILS[code]?.status ?? ""}
                        </td>
                        <td className="hidden px-4 py-3 leading-6 text-neutral-600 sm:table-cell">
                          {ERROR_CODE_DETAILS[code]?.meaning}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>

              <div className="min-w-0">
                <CopyableCodeBlock
                  filename="Problem · 404"
                  content={JSON.stringify(PROBLEM_EXAMPLE, null, 2)}
                  tone="dark"
                />
              </div>
            </div>
          </section>
        </main>
      </div>

      <Footer />
    </div>
  );
}
