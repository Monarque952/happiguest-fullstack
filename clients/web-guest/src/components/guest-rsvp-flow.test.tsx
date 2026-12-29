import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { GuestRsvpFlow } from "./guest-rsvp-flow";

const invitation = {
  accessId: "access-1",
  event: { name: "Mariage test", title: "Célébration", startsAt: "2026-10-10T16:00:00Z", endsAt: null, venue: "Kolwezi", description: null, practicalInformation: "Présentez-vous 15 minutes avant.", rsvpDeadline: null, dietaryPreferencesEnabled: false, accessibilityPreferencesEnabled: false, rsvpPolicy: "OPTIONAL", consentRequired: false, consentVersion: null, rsvpClosed: false },
  displayName: "Famille test",
  capacity: 1,
  guests: [{ id: "guest-1", name: "Invité test" }],
  status: "PENDING",
  confirmedGuestIds: [],
  preferences: {},
  sessions: [{ id: "session-1", name: "Cérémonie", startsAt: "2026-10-10T16:00:00Z", endsAt: "2026-10-10T18:00:00Z", status: "SCHEDULED", venue: "Salle test", address: "1 rue test", city: "Kolwezi" }],
};

describe("GuestRsvpFlow", () => {
  beforeEach(() => { vi.restoreAllMocks(); });

  it("loads an invitation, confirms the assigned guest and submits an RSVP", async () => {
    const fetchMock = vi.spyOn(globalThis, "fetch").mockResolvedValueOnce(new Response(JSON.stringify(invitation), { status: 200, headers: { "Content-Type": "application/json" } })).mockResolvedValueOnce(new Response(JSON.stringify({ accessId: "access-1", status: "ACCEPTED", confirmedGuestIds: ["guest-1"], preferences: {}, version: 1 }), { status: 200, headers: { "Content-Type": "application/json" } }));
    render(<GuestRsvpFlow token="opaque-token" />);
    await waitFor(() => expect(screen.getByText("Célébration")).not.toBeNull());
    expect(screen.getByTestId("guest-rsvp-shell").className).toContain("min-h-[100dvh]");
    expect(screen.getByRole("link", { name: "Aller au contenu principal" }).getAttribute("href")).toBe("#guest-content");
    expect(screen.getByRole("region", { name: "Célébration" })).toBeTruthy();
    expect(screen.getByTestId("guest-brand")).not.toBeNull();
    expect(screen.getByTestId("guest-brand-mark")).not.toBeNull();
    fireEvent.click(screen.getByRole("button", { name: /Je serai présent\(e\)/ }));
    fireEvent.click(screen.getByRole("checkbox", { name: "Invité test" }));
    fireEvent.click(screen.getByRole("button", { name: "Vérifier ma réponse" }));
    fireEvent.click(screen.getByRole("button", { name: "Confirmer ma réponse" }));
    await waitFor(() => expect(screen.getByText("Votre réponse est enregistrée")).not.toBeNull());
    expect(fetchMock).toHaveBeenCalledTimes(2);
    expect(fetchMock.mock.calls[1]?.[0]).toContain("/api/backend/api/v1/public/invitations/access-1/rsvp");
    expect(JSON.parse(String(fetchMock.mock.calls[1]?.[1]?.body))).toMatchObject({ consentAccepted: false });
  });

  it("shows the practical information and consent gate without sending consent before it is accepted", async () => {
    const consentInvitation = { ...invitation, event: { ...invitation.event, consentRequired: true, consentVersion: "2026-1" } };
    const fetchMock = vi.spyOn(globalThis, "fetch").mockResolvedValueOnce(new Response(JSON.stringify(consentInvitation), { status: 200, headers: { "Content-Type": "application/json" } }));
    render(<GuestRsvpFlow token="opaque-token" />);
    await waitFor(() => expect(screen.getByText("Présentez-vous 15 minutes avant.")).not.toBeNull());
    fireEvent.click(screen.getByRole("button", { name: /Je serai présent/ }));
    fireEvent.click(screen.getByRole("checkbox", { name: "Invité test" }));
    fireEvent.click(screen.getByRole("button", { name: "Vérifier ma réponse" }));
    expect(screen.getByText(/version 2026-1/)).not.toBeNull();
    expect(screen.getByRole("button", { name: "Confirmer ma réponse" }).hasAttribute("disabled")).toBe(true);
    expect(fetchMock).toHaveBeenCalledTimes(1);
  });

  it("does not offer RSVP when the event policy says it is not required", async () => {
    const noRsvpInvitation = { ...invitation, event: { ...invitation.event, rsvpPolicy: "NOT_REQUIRED" as const } };
    vi.spyOn(globalThis, "fetch").mockResolvedValueOnce(new Response(JSON.stringify(noRsvpInvitation), { status: 200, headers: { "Content-Type": "application/json" } }));
    render(<GuestRsvpFlow token="opaque-token" />);
    await waitFor(() => expect(screen.getByText("Aucune réponse RSVP n’est demandée")).not.toBeNull());
    expect(screen.queryByRole("button", { name: /Je serai présent/ })).toBeNull();
  });

  it("translates an unknown invitation into a guest-safe message", async () => {
    vi.spyOn(globalThis, "fetch").mockResolvedValueOnce(new Response(JSON.stringify({ error: { code: "INVITATION_LINK_NOT_FOUND", message: "Invitation introuvable." } }), { status: 404, headers: { "Content-Type": "application/json" } }));
    render(<GuestRsvpFlow token="opaque-token" />);
    await waitFor(() => expect(screen.getByText(/inconnu, révoqué/)).not.toBeNull());
    expect(screen.queryByText("opaque-token")).toBeNull();
  });
});
