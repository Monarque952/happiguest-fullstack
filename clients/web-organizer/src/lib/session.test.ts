import { describe, expect, it } from "vitest";
import { normalizeSessionUser } from "./session";

describe("session contract", () => {
  it("accepts the direct user shape returned by the API", () => {
    const user = { id: "u1", username: "organizer", displayName: "Organisateur", role: "EVENT_OWNER", active: true, mustChangePassword: false };
    expect(normalizeSessionUser(user)).toEqual(user);
  });

  it("also accepts an enveloped user for compatible API deployments", () => {
    const user = { id: "u1", username: "organizer", displayName: "Organisateur", role: "EVENT_OWNER", active: true, mustChangePassword: false };
    expect(normalizeSessionUser({ user })).toEqual(user);
  });
});
