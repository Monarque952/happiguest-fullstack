import { describe, expect, it } from "vitest";
import { getPostLoginPath, requiresAuthentication } from "./auth-guard";

describe("organizer route guard", () => {
  it("protects event and profile routes but leaves login public", () => {
    expect(requiresAuthentication("/events")).toBe(true);
    expect(requiresAuthentication("/events/event-1/invitations")).toBe(true);
    expect(requiresAuthentication("/profile")).toBe(true);
    expect(requiresAuthentication("/login")).toBe(false);
  });

  it("sends a temporary-password account to the mandatory password change", () => {
    expect(getPostLoginPath({ mustChangePassword: true })).toBe("/profile?forcePasswordChange=1");
    expect(getPostLoginPath({ mustChangePassword: false })).toBe("/events");
  });
});
