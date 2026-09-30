import type { EventMembership } from "./api";

export type EventMembershipGroup = {
  organizationId: string | null;
  memberships: EventMembership[];
};

export function groupEventMemberships(memberships: EventMembership[]): EventMembershipGroup[] {
  const groups = new Map<string, EventMembershipGroup>();
  for (const membership of memberships) {
    const organizationId = membership.organizationId.trim() || null;
    const key = organizationId ?? "__missing__";
    const group = groups.get(key);
    if (group) group.memberships.push(membership);
    else groups.set(key, { organizationId, memberships: [membership] });
  }
  return [...groups.values()];
}

export function organizationLabel(group: EventMembershipGroup): string {
  if (!group.organizationId) return "Organisation non renseignée";
  return `Organisation ${group.organizationId.slice(0, 8)}`;
}
