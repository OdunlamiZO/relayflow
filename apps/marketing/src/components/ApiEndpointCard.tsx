// Docs: docs/codebase-components.md#public-api-docs-page-and-public-apits
import { CopyableCodeBlock } from "@/components/CopyableCodeBlock";
import type { ApiEndpoint, ApiField, HttpMethod } from "@/lib/public-api";

const METHOD_CLASSNAMES: Record<HttpMethod, string> = {
  get: "border-green-border bg-green-bg text-green-text",
  post: "border-blue-border bg-blue-bg text-blue-text",
  put: "border-yellow-border bg-yellow-bg text-yellow-text",
  patch: "border-purple-border bg-purple-bg text-purple-text",
  delete: "border-red-border bg-red-bg text-red-text",
};

type MethodBadgeProps = {
  method: HttpMethod;
  size?: "small" | "regular";
};

export function MethodBadge({ method, size = "regular" }: MethodBadgeProps) {
  const sizeClassName =
    size === "small" ? "w-12 px-1 py-0.5 text-[9px]" : "px-2 py-1 text-[11px]";

  return (
    <span
      className={`inline-flex flex-shrink-0 justify-center rounded-md border font-mono font-bold uppercase tracking-wide ${METHOD_CLASSNAMES[method]} ${sizeClassName}`}
    >
      {method}
    </span>
  );
}

type InlineCodeProps = {
  text: string;
};

export function InlineCode({ text }: InlineCodeProps) {
  return (
    <>
      {text.split("`").map((part, index) =>
        index % 2 === 1 ? (
          <code
            key={index}
            className="rounded bg-neutral-200 px-1 py-px font-mono text-[0.92em] text-primary"
          >
            {part}
          </code>
        ) : (
          part
        )
      )}
    </>
  );
}

type FieldTableProps = {
  title: string;
  fields: ApiField[];
};

function FieldTable({ title, fields }: FieldTableProps) {
  if (fields.length === 0) {
    return null;
  }

  return (
    <div className="mt-6">
      <h4 className="m-0 text-xs font-semibold uppercase tracking-wider text-neutral-500">
        {title}
      </h4>

      <dl className="mt-3 divide-y divide-neutral-300 rounded-lg border border-neutral-300">
        {fields.map((field) => (
          <div key={field.name} className="px-4 py-3">
            <dt className="flex flex-wrap items-center gap-x-2 gap-y-1">
              <code className="font-mono text-[13px] font-semibold text-primary">
                {field.name}
              </code>
              <span className="font-mono text-[11px] text-neutral-500">
                {field.type}
              </span>
              {field.required && (
                <span className="rounded border border-red-border bg-red-bg px-1.5 py-px text-[9px] font-semibold uppercase tracking-wide text-red-text">
                  Required
                </span>
              )}
            </dt>

            {field.description && (
              <dd className="m-0 mt-1 text-[13px] leading-6 text-neutral-600">
                <InlineCode text={field.description} />
              </dd>
            )}
          </div>
        ))}
      </dl>
    </div>
  );
}

type Props = {
  endpoint: ApiEndpoint;
};

export function ApiEndpointCard({ endpoint }: Props) {
  return (
    <article
      id={endpoint.id}
      className="scroll-mt-24 overflow-hidden rounded-2xl border border-neutral-300 bg-neutral-100 shadow-sm"
    >
      <header className="flex flex-wrap items-center gap-3 border-b border-neutral-300 bg-neutral-200 px-5 py-4">
        <MethodBadge method={endpoint.method} />
        <code className="break-all font-mono text-sm font-semibold text-primary">
          {endpoint.path}
        </code>
        <a
          href={`#${endpoint.id}`}
          aria-label={`Link to ${endpoint.summary}`}
          className="ml-auto text-neutral-400 transition-colors hover:text-accent"
        >
          <span
            className="material-symbols-rounded text-[18px]"
            aria-hidden="true"
          >
            link
          </span>
        </a>
      </header>

      <div className="grid grid-cols-1 gap-8 p-5 xl:grid-cols-2 xl:p-6">
        <div className="min-w-0">
          <h3 className="m-0 text-base font-semibold text-primary">
            {endpoint.summary}
          </h3>

          {endpoint.description && (
            <p className="mt-2 text-sm leading-6 text-neutral-600">
              <InlineCode text={endpoint.description} />
            </p>
          )}

          <FieldTable title="Parameters" fields={endpoint.parameters} />
          <FieldTable title="Request body" fields={endpoint.requestFields} />

          {endpoint.errors.length > 0 && (
            <div className="mt-6">
              <h4 className="m-0 text-xs font-semibold uppercase tracking-wider text-neutral-500">
                Errors
              </h4>

              <ul className="mt-3 flex flex-col gap-2">
                {endpoint.errors.map((error) => (
                  <li
                    key={error.status}
                    className="flex items-start gap-3 text-[13px] leading-6 text-neutral-600"
                  >
                    <span className="mt-0.5 flex-shrink-0 rounded border border-neutral-300 bg-neutral-200 px-1.5 font-mono text-[11px] font-semibold text-neutral-700">
                      {error.status}
                    </span>
                    <span>
                      <InlineCode text={error.description} />
                      {error.codes.length > 0 && (
                        <span className="text-neutral-500">
                          {" "}
                          ({error.codes.join(", ")})
                        </span>
                      )}
                    </span>
                  </li>
                ))}
              </ul>
            </div>
          )}
        </div>

        <div className="flex min-w-0 flex-col gap-4">
          <CopyableCodeBlock
            filename="Request"
            content={endpoint.curl}
            tone="dark"
          />

          {endpoint.responseExample !== null && (
            <CopyableCodeBlock
              filename={`Response · ${endpoint.responseStatus}`}
              content={JSON.stringify(endpoint.responseExample, null, 2)}
              tone="dark"
            />
          )}
        </div>
      </div>
    </article>
  );
}
