import { describe, expect, it } from "vitest";
import { getOrganizerAccountNavItems, getOrganizerNavItems, isOrganizerNavItemActive } from "./organizer-navigation";

describe("organizer navigation", () => {
  it("builds the complete event navigation for the selected event", () => {
    expect(getOrganizerNavItems("event-42").map((item) => [item.label, item.href])).toEqual([
      ["Vue d’ensemble", "/events/event-42"],
      ["Invitations", "/events/event-42/invitations"],
      ["Tables", "/events/event-42/tables"],
      ["Équipe", "/events/event-42/team"],
      ["Planning", "/events/event-42/planning"],
      ["Billetterie", "/events/event-42/tickets"],
      ["Opérations", "/events/event-42/operations"],
      ["Réservations", "/events/event-42/reservations"],
      ["Contrôle d’accès", "/events/event-42/access"],
      ["Paramètres", "/events/event-42/settings"],
    ]);
  });

  it("keeps the overview active only on the event root", () => {
    const [overview, invitations] = getOrganizerNavItems("event-42");

    expect(isOrganizerNavItemActive(overview, "/events/event-42")).toBe(true);
    expect(isOrganizerNavItemActive(overview, "/events/event-42/invitations")).toBe(false);
    expect(isOrganizerNavItemActive(invitations, "/events/event-42/invitations/archived")).toBe(true);
  });

  it("provides account navigation when no event is selected", () => {
    expect(getOrganizerAccountNavItems().map((item) => [item.label, item.href])).toEqual([
      ["Vos événements", "/events"],
      ["Commandes", "/commerce"],
      ["Mon profil", "/profile"],
    ]);
  });
});
