// Docs: docs/codebase-components.md#public-api-docs-page-and-public-apits
import { readFileSync } from "node:fs";
import { join } from "node:path";
import { parse } from "yaml";

export type HttpMethod = "get" | "post" | "put" | "patch" | "delete";

export type ApiField = {
  name: string;
  type: string;
  required: boolean;
  description: string;
};

export type ApiErrorResponse = {
  status: string;
  description: string;
  codes: string[];
};

export type ApiEndpoint = {
  id: string;
  method: HttpMethod;
  path: string;
  summary: string;
  description: string;
  parameters: ApiField[];
  requestFields: ApiField[];
  requestExample: unknown;
  responseStatus: string;
  responseExample: unknown;
  errors: ApiErrorResponse[];
  curl: string;
};

export type ApiGroup = {
  id: string;
  title: string;
  description: string;
  endpoints: ApiEndpoint[];
};

export type PublicApiReference = {
  groups: ApiGroup[];
  errorCodes: string[];
};

type Schema = {
  $ref?: string;
  allOf?: Schema[];
  type?: string;
  format?: string;
  enum?: unknown[];
  example?: unknown;
  description?: string;
  nullable?: boolean;
  required?: string[];
  properties?: Record<string, Schema>;
  items?: Schema;
  additionalProperties?: boolean | Schema;
  maxLength?: number;
  minItems?: number;
  maxItems?: number;
  default?: unknown;
  maximum?: number;
};

type Parameter = {
  $ref?: string;
  name: string;
  in: string;
  required?: boolean;
  description?: string;
  schema?: Schema;
};

type MediaType = {
  schema?: Schema;
  examples?: Record<string, { value?: { code?: string } }>;
};

type Response = {
  $ref?: string;
  description?: string;
  content?: Record<string, MediaType>;
};

type Operation = {
  operationId: string;
  summary?: string;
  description?: string;
  parameters?: Parameter[];
  requestBody?: { content?: Record<string, MediaType> };
  responses?: Record<string, Response>;
};

export type OpenApiDocument = {
  paths: Record<string, Partial<Record<HttpMethod, Operation>>>;
  components?: Record<string, Record<string, unknown>>;
};

export const PUBLIC_API_PREFIX = "/public/v1";

export const EXAMPLE_API_BASE_URL = "https://api.example.com";

const METHODS: HttpMethod[] = ["get", "post", "put", "patch", "delete"];

const MAX_FIELD_DEPTH = 3;

const EXAMPLE_UUID = "6f1c2a3e-5b8d-4c1f-9e2a-7d3b4c5e6f70";

const EXAMPLE_DATE_TIME = "2026-12-17T09:30:00Z";

const GROUPS: Array<{ id: string; title: string; description: string }> = [
  {
    id: "conversations",
    title: "Conversations",
    description:
      "Find a contact's conversation, for example after a contact.created webhook, and read its state.",
  },
  {
    id: "messages",
    title: "Messages",
    description:
      "Read a conversation's history and send a message to the customer on their channel.",
  },
  {
    id: "contacts",
    title: "Contacts",
    description:
      "Keep RelayFlow in step with your own records by setting tags on a contact.",
  },
  {
    id: "broadcasts",
    title: "Broadcasts",
    description:
      "Send one message to many conversations with a single call. RelayFlow paces the sends in the background and records each recipient's result.",
  },
];

export function loadPublicApiReference(): PublicApiReference {
  const raw = readFileSync(
    /* turbopackIgnore: true */ join(
      process.cwd(),
      "..",
      "..",
      "packages",
      "contracts",
      "openapi.yaml"
    ),
    "utf-8"
  );

  return buildPublicApiReference(parse(raw) as OpenApiDocument);
}

export function buildPublicApiReference(
  document: OpenApiDocument
): PublicApiReference {
  const endpointsByGroup = new Map<string, ApiEndpoint[]>();

  for (const [path, operations] of Object.entries(document.paths)) {
    if (!path.startsWith(PUBLIC_API_PREFIX + "/")) {
      continue;
    }

    for (const method of METHODS) {
      const operation = operations[method];

      if (!operation) {
        continue;
      }

      const groupId = groupFor(path);
      const endpoints = endpointsByGroup.get(groupId) ?? [];
      endpoints.push(toEndpoint(document, method, path, operation));
      endpointsByGroup.set(groupId, endpoints);
    }
  }

  const knownGroups = GROUPS.filter((group) => endpointsByGroup.has(group.id));
  const otherGroups = [...endpointsByGroup.keys()]
    .filter((id) => !GROUPS.some((group) => group.id === id))
    .map((id) => ({
      id,
      title: id.charAt(0).toUpperCase() + id.slice(1),
      description: "",
    }));

  const problem = resolve<Schema>(document, {
    $ref: "#/components/schemas/Problem",
  });
  const errorCodes = (problem.properties?.code?.enum ?? []).map(String);

  return {
    groups: [...knownGroups, ...otherGroups].map((group) => ({
      ...group,
      endpoints: endpointsByGroup.get(group.id) ?? [],
    })),
    errorCodes,
  };
}

export function exampleFor(
  document: OpenApiDocument,
  schemaOrReference: Schema | undefined,
  depth = 0
): unknown {
  if (!schemaOrReference || depth > 6) {
    return null;
  }

  const schema = merged(document, schemaOrReference);

  if (schema.example !== undefined) {
    return schema.example;
  }

  if (schema.enum && schema.enum.length > 0) {
    return schema.enum[0];
  }

  if (schema.type === "array") {
    return [exampleFor(document, schema.items, depth + 1)];
  }

  if (schema.type === "object" || schema.properties) {
    if (schema.properties) {
      return Object.fromEntries(
        Object.entries(schema.properties).map(([name, property]) => [
          name,
          exampleFor(document, property, depth + 1),
        ])
      );
    }

    if (typeof schema.additionalProperties === "object") {
      return {
        key: exampleFor(document, schema.additionalProperties, depth + 1),
      };
    }

    return {};
  }

  return scalarExample(schema);
}

export function fieldsFor(
  document: OpenApiDocument,
  schemaOrReference: Schema | undefined,
  prefix = "",
  depth = 0
): ApiField[] {
  if (!schemaOrReference || depth >= MAX_FIELD_DEPTH) {
    return [];
  }

  const schema = resolve<Schema>(document, schemaOrReference);

  if (!schema.properties) {
    return [];
  }

  const required = new Set(schema.required ?? []);

  return Object.entries(schema.properties).flatMap(
    ([name, propertyOrReference]) => {
      const property = merged(document, propertyOrReference);
      const fieldName = prefix + name;
      const field: ApiField = {
        name: fieldName,
        type: typeLabel(document, property),
        required: required.has(name),
        description: describe(property),
      };

      const items =
        property.type === "array" && property.items
          ? resolve<Schema>(document, property.items)
          : null;

      if (items?.properties) {
        return [
          field,
          ...fieldsFor(document, items, fieldName + "[].", depth + 1),
        ];
      }

      if (property.properties) {
        return [
          field,
          ...fieldsFor(document, property, fieldName + ".", depth + 1),
        ];
      }

      return [field];
    }
  );
}

export function curlFor(
  method: HttpMethod,
  path: string,
  requestExample: unknown
): string {
  const url = EXAMPLE_API_BASE_URL + path.replace(/\{[^}]+\}/g, EXAMPLE_UUID);
  const lines = [`curl -X ${method.toUpperCase()} "${url}"`];
  lines.push(`  -H "X-Api-Key: $RELAYFLOW_API_KEY"`);

  if (requestExample !== null && requestExample !== undefined) {
    const body = JSON.stringify(requestExample, null, 2)
      .split("\n")
      .join("\n  ");
    lines.push(`  -H "Content-Type: application/json"`);
    lines.push(`  -d '${body}'`);
  }

  return lines.join(" \\\n");
}

function toEndpoint(
  document: OpenApiDocument,
  method: HttpMethod,
  path: string,
  operation: Operation
): ApiEndpoint {
  const parameters = (operation.parameters ?? [])
    .map((parameter) => resolve<Parameter>(document, parameter))
    .map((parameter) => ({
      name: parameter.name,
      type:
        `${parameter.in} · ` +
        typeLabel(document, parameter.schema ?? { type: "string" }),
      required: parameter.required ?? false,
      description: [
        parameter.description ?? "",
        parameter.schema?.default !== undefined
          ? `Default ${String(parameter.schema.default)}.`
          : "",
        parameter.schema?.maximum !== undefined
          ? `At most ${parameter.schema.maximum}.`
          : "",
      ]
        .filter(Boolean)
        .join(" "),
    }));

  const requestSchema =
    operation.requestBody?.content?.["application/json"]?.schema;
  const requestExample = requestSchema
    ? exampleFor(document, requestSchema)
    : null;

  const responses = Object.entries(operation.responses ?? {});
  const success = responses.find(([status]) => status.startsWith("2"));
  const successResponse = success
    ? resolve<Response>(document, success[1])
    : undefined;
  const successSchema = successResponse?.content?.["application/json"]?.schema;

  const errors = responses
    .filter(([status]) => !status.startsWith("2"))
    .map(([status, responseOrReference]) => {
      const response = resolve<Response>(document, responseOrReference);
      const examples =
        response.content?.["application/problem+json"]?.examples ?? {};

      return {
        status,
        description: response.description ?? "",
        codes: Object.values(examples)
          .map((example) => example.value?.code)
          .filter((code): code is string => Boolean(code)),
      };
    })
    .sort((left, right) => left.status.localeCompare(right.status));

  return {
    id: slugify(operation.operationId),
    method,
    path,
    summary: operation.summary ?? "",
    description: operation.description ?? "",
    parameters,
    requestFields: fieldsFor(document, requestSchema),
    requestExample,
    responseStatus: success?.[0] ?? "200",
    responseExample: successSchema ? exampleFor(document, successSchema) : null,
    errors,
    curl: curlFor(method, path, requestExample),
  };
}

function groupFor(path: string): string {
  const segments = path.slice(PUBLIC_API_PREFIX.length + 1).split("/");

  if (segments[0] === "conversations" && segments.includes("messages")) {
    return "messages";
  }

  return segments[0];
}

function resolve<T extends { $ref?: string }>(
  document: OpenApiDocument,
  value: T
): T {
  if (!value.$ref) {
    return value;
  }

  const target = value.$ref
    .replace(/^#\//, "")
    .split("/")
    .reduce<unknown>(
      (node, part) => (node as Record<string, unknown> | undefined)?.[part],
      document
    );

  if (!target) {
    throw new Error(`openapi.yaml has no ${value.$ref}`);
  }

  return resolve(document, target as T);
}

function merged(document: OpenApiDocument, schemaOrReference: Schema): Schema {
  const schema = resolve<Schema>(document, schemaOrReference);

  if (!schema.allOf) {
    return schema;
  }

  const { allOf, ...rest } = schema;

  return allOf.reduce<Schema>(
    (combined, part) => ({ ...merged(document, part), ...combined }),
    rest
  );
}

function typeLabel(
  document: OpenApiDocument,
  schemaOrReference: Schema
): string {
  const schema = merged(document, schemaOrReference);
  const nullable = schema.nullable ? " | null" : "";

  if (schema.enum) {
    return schema.enum.map(String).join(" | ") + nullable;
  }

  if (schema.type === "array") {
    return `${schema.items ? typeLabel(document, schema.items) : "any"}[]`;
  }

  if (schema.type === "object" && !schema.properties) {
    return typeof schema.additionalProperties === "object"
      ? `map of ${typeLabel(document, schema.additionalProperties)}` + nullable
      : "object" + nullable;
  }

  if (schema.properties) {
    return "object" + nullable;
  }

  return (schema.format ?? schema.type ?? "any") + nullable;
}

function describe(schema: Schema): string {
  const limits = [
    schema.maxLength !== undefined
      ? `Up to ${schema.maxLength} characters.`
      : "",
    schema.minItems !== undefined && schema.maxItems !== undefined
      ? `${schema.minItems}–${schema.maxItems} items.`
      : schema.maxItems !== undefined
        ? `Up to ${schema.maxItems} items.`
        : "",
  ];

  return [schema.description ?? "", ...limits].filter(Boolean).join(" ");
}

function scalarExample(schema: Schema): unknown {
  if (schema.nullable && schema.type === "string" && !schema.format) {
    return null;
  }

  if (schema.format === "uuid") {
    return EXAMPLE_UUID;
  }

  if (schema.format === "date-time") {
    return EXAMPLE_DATE_TIME;
  }

  if (schema.type === "integer" || schema.type === "number") {
    return 0;
  }

  if (schema.type === "boolean") {
    return false;
  }

  return "string";
}

function slugify(value: string): string {
  return value
    .replace(/([a-z0-9])([A-Z])/g, "$1-$2")
    .toLowerCase()
    .replace(/[^a-z0-9]+/g, "-");
}
