import { describe, expect, it } from "vitest";
import { apiFetch, buildApiHeaders, toApiError } from "./api";

describe("organizer API transport", () => {
  it("propagates event and request context without exposing credentials", () => {
    const headers = buildApiHeaders({ eventId: "event-1", requestId: "request-1" });

    expect(headers.get("X-Event-ID")).toBe("event-1");
    expect(headers.get("X-Request-ID")).toBe("request-1");
    expect(headers.get("Authorization")).toBeNull();
  });

  it("normalizes an API error envelope into a user-safe error", async () => {
    const error = await toApiError(new Response(JSON.stringify({ error: {
      code: "FORBIDDEN",
      message: "Accès refusé.",
      requestId: "request-2",
    } }), { status: 403 }));

    expect(error.code).toBe("FORBIDDEN");
    expect(error.message).toBe("Accès refusé.");
    expect(error.requestId).toBe("request-2");
  });

  it("uses a stable network error when fetch cannot reach the proxy", async () => {
    const originalFetch = globalThis.fetch;
    globalThis.fetch = async () => { throw new TypeError("offline"); };
    await expect(apiFetch("/api/v1/me/events")).rejects.toMatchObject({ code: "NETWORK_ERROR" });
    globalThis.fetch = originalFetch;
  });
});
