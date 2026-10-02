// @vitest-environment jsdom
import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { describe, expect, it, vi } from "vitest";
import { GuestLinkControls } from "./guest-link-controls";

const { apiFetch } = vi.hoisted(() => ({ apiFetch: vi.fn() }));
vi.mock("@/lib/api", () => ({ apiFetch }));

describe("GuestLinkControls", () => {
  it("generates a guest link and exposes copy and revoke actions", async () => {
    apiFetch.mockResolvedValueOnce({ accessId: "access-1", url: "https://invite.happinesskolwezi.com/i/token-1" });
    render(<GuestLinkControls eventId="event-1" invitationId="invitation-1" />);

    fireEvent.click(screen.getByRole("button", { name: "Créer le lien invité" }));
    await waitFor(() => expect(screen.getByDisplayValue("https://invite.happinesskolwezi.com/i/token-1")).not.toBeNull());
    expect(screen.getByRole("button", { name: "Copier le lien" })).not.toBeNull();
    expect(screen.getByRole("button", { name: "Révoquer" })).not.toBeNull();
    expect(apiFetch).toHaveBeenCalledWith(
      "/api/v1/events/event-1/invitations/invitation-1/guest-link",
      expect.objectContaining({ method: "POST" }),
      expect.objectContaining({ eventId: "event-1" }),
    );
  });
});
