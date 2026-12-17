// Docs: docs/codebase-components.md#public-api-docs-page-and-public-apits
import { describe, expect, it } from "vitest";

import {
  type OpenApiDocument,
  buildPublicApiReference,
  curlFor,
  exampleFor,
  fieldsFor,
  loadPublicApiReference,
} from "./public-api";

const DOCUMENT: OpenApiDocument = {
  paths: {
    "/health": { get: { operationId: "getHealth" } },
    "/public/v1/widgets": {
      post: {
        operationId: "publicCreateWidget",
        summary: "Create a widget",
        requestBody: {
          content: {
            "application/json": {
              schema: { $ref: "#/components/schemas/CreateWidgetRequest" },
            },
          },
        },
        responses: {
          "201": {
            description: "Created",
            content: {
              "application/json": {
                schema: { $ref: "#/components/schemas/Widget" },
              },
            },
          },
          "400": { $ref: "#/components/responses/InvalidRequest" },
        },
      },
    },
    "/public/v1/conversations/{conversationId}/messages": {
      get: { operationId: "publicListMessages", responses: {} },
    },
  },
  components: {
    schemas: {
      CreateWidgetRequest: {
        type: "object",
        required: ["name"],
        properties: {
          name: { type: "string", maxLength: 50, description: "Its name." },
          parts: {
            type: "array",
            items: {
              type: "object",
              properties: { size: { type: "integer" } },
            },
          },
          labels: { type: "object", additionalProperties: { type: "string" } },
        },
      },
      Widget: {
        type: "object",
        properties: {
          id: { type: "string", format: "uuid" },
          colour: { type: "string", enum: ["RED", "BLUE"] },
          note: { type: "string", example: "Hello" },
        },
      },
      Problem: {
        type: "object",
        properties: { code: { type: "string", enum: ["INVALID_REQUEST"] } },
      },
    },
    responses: {
      InvalidRequest: {
        description: "Bad input",
        content: {
          "application/problem+json": {
            examples: {
              INVALID_REQUEST: { value: { code: "INVALID_REQUEST" } },
            },
          },
        },
      },
    },
  },
};

describe("buildPublicApiReference", () => {
  it("keeps only public endpoints and groups messages on their own", () => {
    const reference = buildPublicApiReference(DOCUMENT);

    expect(reference.groups.map((group) => group.id)).toEqual([
      "messages",
      "widgets",
    ]);
    expect(reference.errorCodes).toEqual(["INVALID_REQUEST"]);
  });

  it("describes an endpoint's body, response and errors", () => {
    const endpoint = buildPublicApiReference(DOCUMENT).groups[1].endpoints[0];

    expect(endpoint.id).toBe("public-create-widget");
    expect(endpoint.responseStatus).toBe("201");
    expect(endpoint.responseExample).toEqual({
      id: "6f1c2a3e-5b8d-4c1f-9e2a-7d3b4c5e6f70",
      colour: "RED",
      note: "Hello",
    });
    expect(endpoint.errors).toEqual([
      { status: "400", description: "Bad input", codes: ["INVALID_REQUEST"] },
    ]);
  });
});

describe("fieldsFor", () => {
  it("lists nested fields with their types and limits", () => {
    const fields = fieldsFor(DOCUMENT, {
      $ref: "#/components/schemas/CreateWidgetRequest",
    });

    expect(fields).toEqual([
      {
        name: "name",
        type: "string",
        required: true,
        description: "Its name. Up to 50 characters.",
      },
      { name: "parts", type: "object[]", required: false, description: "" },
      {
        name: "parts[].size",
        type: "integer",
        required: false,
        description: "",
      },
      {
        name: "labels",
        type: "map of string",
        required: false,
        description: "",
      },
    ]);
  });
});

describe("exampleFor and curlFor", () => {
  it("builds a request example and a curl command with the body", () => {
    const example = exampleFor(DOCUMENT, {
      $ref: "#/components/schemas/CreateWidgetRequest",
    });

    expect(example).toEqual({
      name: "string",
      parts: [{ size: 0 }],
      labels: { key: "string" },
    });
    expect(
      curlFor("post", "/public/v1/widgets/{widgetId}", { name: "a" })
    ).toBe(
      [
        'curl -X POST "https://api.example.com/public/v1/widgets/6f1c2a3e-5b8d-4c1f-9e2a-7d3b4c5e6f70"',
        '  -H "X-Api-Key: $RELAYFLOW_API_KEY"',
        '  -H "Content-Type: application/json"',
        `  -d '{\n    "name": "a"\n  }'`,
      ].join(" \\\n")
    );
  });
});

describe("loadPublicApiReference", () => {
  it("reads the real contract, including broadcasts", () => {
    const reference = loadPublicApiReference();
    const broadcasts = reference.groups.find(
      (group) => group.id === "broadcasts"
    );

    expect(broadcasts?.endpoints.map((endpoint) => endpoint.path)).toEqual([
      "/public/v1/broadcasts",
      "/public/v1/broadcasts/{broadcastId}",
      "/public/v1/broadcasts/{broadcastId}/recipients",
    ]);
    expect(reference.errorCodes).toContain("CHANNEL_DELIVERY_FAILED");
  });
});
