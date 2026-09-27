import { describe, expect, it } from "vitest";
import { buildEventRequest, buildInvitationRequest, buildInvitationUpdate, buildMembershipRequest, buildTableRequest } from "./organizer-actions";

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

  it("builds a bounded event payload and omits empty dates", () => {
    expect(buildEventRequest("  Mariage Ameno  ", "2026-10-01", "")).toEqual({ name: "Mariage Ameno", startsAt: "2026-10-01T00:00:00Z", endsAt: null });
  });

  it("rejects an empty event name", () => {
    expect(() => buildEventRequest("", "", "")).toThrow("name");
  });

  it("preserves existing guest IDs when building an invitation update", () => {
    expect(buildInvitationUpdate({ displayName: "Ameno", type: "COUPLE", capacity: "2", tableId: "table-1", phone: "", notes: "", guests: [{ id: "guest-2", name: "Maria" }, { name: "Paul" }] })).toEqual({
      displayName: "Ameno", type: "COUPLE", capacity: 2, tableId: "table-1", phone: null, notes: null,
      guests: [{ id: "guest-2", name: "Maria" }, { name: "Paul" }],
    });
  });
});
