import assert from "node:assert/strict";
import test from "node:test";
import { HappiGuestApiError, HappiGuestClient } from "../dist/index.js";

test("sends auth, event and idempotency headers and reads additive pagination", async () => {
  let captured;
  const client = new HappiGuestClient({
    baseUrl: "https://example.test",
    accessToken: "access",
    fetch: async (url, init) => {
      captured = { url, init };
      return new Response(JSON.stringify([]), { status: 200, headers: { "X-Page": "1", "X-Page-Size": "50", "X-Has-Next": "true" } });
    },
  });
  const result = await client.listInvitations("Jean", 1, 50, { eventId: "event", requestId: "request", idempotencyKey: "key" });
  assert.equal(result.page.hasNext, true);
  assert.equal(captured.init.headers.get("Authorization"), "Bearer access");
  assert.equal(captured.init.headers.get("X-Event-ID"), "event");
  assert.equal(captured.init.headers.get("X-Request-ID"), "request");
  assert.equal(captured.init.headers.get("Idempotency-Key"), "key");
});

test("maps the documented error envelope", async () => {
  const client = new HappiGuestClient({
    baseUrl: "https://example.test",
    fetch: async () => new Response(JSON.stringify({ error: { code: "FORBIDDEN", message: "No", requestId: "r" } }), { status: 403 }),
  });
  await assert.rejects(() => client.dashboard(), (error) => error instanceof HappiGuestApiError && error.code === "FORBIDDEN" && error.requestId === "r");
});
