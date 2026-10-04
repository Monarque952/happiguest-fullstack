import { describe, expect, it } from "vitest";
import type { EventMembership } from "./api";
import { getOperationalEventMemberships, groupEventMemberships } from "./event-groups";

const membership = (overrides: Partial<EventMembership>): EventMembership => ({
  id: crypto.randomUUID(),
  eventId: crypto.randomUUID(),
  eventName: "Événement",
  organizationId: "org-default",
  userId: "user-1",
  role: "EVENT_OWNER",
  status: "ACTIVE",
  ...overrides,
});

describe("groupEventMemberships", () => {
  it("groups events by organization and preserves event order", () => {
    const first = membership({ organizationId: "org-a", eventName: "Mariage A" });
    const second = membership({ organizationId: "org-b", eventName: "Soirée B" });
    const third = membership({ organizationId: "org-a", eventName: "Réception A" });

    expect(groupEventMemberships([first, second, third])).toEqual([
      { organizationId: "org-a", memberships: [first, third] },
      { organizationId: "org-b", memberships: [second] },
    ]);
  });

  it("keeps memberships without an organization identifier together", () => {
    const first = membership({ organizationId: "", eventName: "Sans organisation 1" });
    const second = membership({ organizationId: "", eventName: "Sans organisation 2" });

    expect(groupEventMemberships([first, second])).toEqual([
      { organizationId: null, memberships: [first, second] },
    ]);
  });
});

describe("getOperationalEventMemberships", () => {
  it("excludes archived events even when their membership is active", () => {
    const active = membership({ eventStatus: "ACTIVE", operational: true });
    const archived = membership({ eventStatus: "ARCHIVED", operational: false });

    expect(getOperationalEventMemberships([active, archived])).toEqual([active]);
  });
});
