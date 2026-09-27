import { describe, expect, it } from "vitest";
import { buildInvitationRequest, buildMembershipRequest, buildTableRequest } from "./organizer-actions";

describe("organizer mutation payloads", () => {
  it("trims membership identity but preserves the selected event role", () => {
    expect(buildMembershipRequest("  user-id  ", "EVENT_MANAGER")).toEqual({ userId: "user-id", role: "EVENT_MANAGER" });
  });

  it("keeps an empty table capacity nullable and rejects non-positive values", () => {
    expect(buildTableRequest("  Table A  ", "")).toEqual({ name: "Table A", capacity: null });
    expect(() => buildTableRequest("Table A", "0")).toThrow("capacity");
  });

  it("maps comma-separated guest names without generating a QR", () => {
    expect(buildInvitationRequest({ qrValue: " QR-opaque ", displayName: " Ameno ", type: "COUPLE", capacity: "2", guestNames: " Jean, Marie " })).toEqual({
      qrValue: "QR-opaque",
      displayName: "Ameno",
      type: "COUPLE",
      capacity: 2,
      guests: [{ name: "Jean" }, { name: "Marie" }],
    });
  });
});
