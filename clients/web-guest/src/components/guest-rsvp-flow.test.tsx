import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { GuestRsvpFlow } from "./guest-rsvp-flow";

const invitation = {
  accessId: "access-1",
  event: { name: "Mariage test", title: "Célébration", startsAt: "2026-10-10T16:00:00Z", endsAt: null, venue: "Kolwezi", description: null, practicalInformation: null, rsvpDeadline: null, dietaryPreferencesEnabled: false, accessibilityPreferencesEnabled: false },
  displayName: "Famille test",
  capacity: 1,
  guests: [{ id: "guest-1", name: "Invité test" }],
  status: "PENDING",
  confirmedGuestIds: [],
  preferences: {},
};

describe("GuestRsvpFlow", () => {
  beforeEach(() => { vi.restoreAllMocks(); });

  it("loads an invitation, confirms the assigned guest and submits an RSVP", async () => {
    const fetchMock = vi.spyOn(globalThis, "fetch").mockResolvedValueOnce(new Response(JSON.stringify(invitation), { status: 200, headers: { "Content-Type": "application/json" } })).mockResolvedValueOnce(new Response(JSON.stringify({ accessId: "access-1", status: "ACCEPTED", confirmedGuestIds: ["guest-1"], preferences: {}, version: 0 }), { status: 200, headers: { "Content-Type": "application/json" } }));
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
  });
});
