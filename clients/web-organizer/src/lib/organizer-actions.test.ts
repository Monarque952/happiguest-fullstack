import { describe, expect, it } from "vitest";
import { buildEventUpdateRequest, buildInvitationRequest, buildInvitationUpdateRequest, buildMembershipRequest, buildMembershipUpdateRequest, buildTableRequest, getInvitationStatusActions } from "./organizer-actions";

describe("organizer mutation payloads", () => {
  it("normalise les mises à jour d’événement avant envoi", () => {
    expect(buildEventUpdateRequest({ name: "  Gala 2026 ", startsAt: "2026-10-03T18:00", endsAt: "2026-10-03T23:00" })).toEqual({
      name: "Gala 2026",
      startsAt: "2026-10-03T18:00",
      endsAt: "2026-10-03T23:00",
    });
    expect(() => buildEventUpdateRequest({ name: " ", startsAt: "", endsAt: "" })).toThrow("name");
  });

  it("exposes the same safe invitation actions for desktop and mobile views", () => {
    expect(getInvitationStatusActions("ACTIVE")).toEqual({ canEdit: true, statusAction: "block", canCancel: true });
    expect(getInvitationStatusActions("BLOCKED")).toEqual({ canEdit: true, statusAction: "unblock", canCancel: true });
    expect(getInvitationStatusActions("CANCELLED")).toEqual({ canEdit: false, statusAction: null, canCancel: false });
  });
  it("trims membership identity but preserves the selected event role", () => {
    expect(buildMembershipRequest("  user-id  ", "EVENT_MANAGER")).toEqual({ userId: "user-id", role: "EVENT_MANAGER" });
  });

  it("valide le rôle et la date d’expiration d’une membership", () => {
    expect(buildMembershipUpdateRequest(" SUPERVISOR ", "2026-12-01T12:00")).toEqual({ role: "SUPERVISOR", expiresAt: "2026-12-01T12:00" });
    expect(() => buildMembershipUpdateRequest("", "")).toThrow("role");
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

  it("preserves optional table notes for create and update", () => {
    expect(buildTableRequest("Table A", "4", "  Près de la scène  ")).toEqual({ name: "Table A", capacity: 4, notes: "Près de la scène" });
  });

  it("builds an invitation update without sending the immutable QR value", () => {
    expect(buildInvitationUpdateRequest({ displayName: " Ameno ", type: "GROUP", capacity: "4", guestNames: " Jean, Marie ", tableId: "table-1" })).toEqual({
      displayName: "Ameno",
      type: "GROUP",
      capacity: 4,
      tableId: "table-1",
      guests: [{ name: "Jean" }, { name: "Marie" }],
    });
  });
});
