import type { InvitationSummary } from "./api";

const MEMBERSHIP_ROLES = ["EVENT_MANAGER", "SUPERVISOR", "CHECKIN_AGENT", "VENDOR"] as const;

export function getInvitationStatusActions(status: InvitationSummary["status"]) {
  if (status === "CANCELLED") return { canEdit: false, statusAction: null, canCancel: false } as const;
  return { canEdit: true, statusAction: status === "BLOCKED" ? "unblock" : "block", canCancel: true } as const;
}

export function buildMembershipRequest(userId: string, role: string) {
  const normalized = userId.trim();
  if (!normalized) throw new Error("userId est obligatoire.");
  return { userId: normalized, role };
}

export function buildMembershipUpdateRequest(role: string, expiresAt: string) {
  const normalizedRole = role.trim().toUpperCase();
  if (!MEMBERSHIP_ROLES.includes(normalizedRole as typeof MEMBERSHIP_ROLES[number])) throw new Error("role est obligatoire.");
  return { role: normalizedRole, expiresAt: expiresAt.trim() || null };
}

export function buildEventUpdateRequest(input: { name: string; startsAt: string; endsAt: string }) {
  const name = input.name.trim();
  if (!name) throw new Error("name est obligatoire.");
  return { name, startsAt: input.startsAt.trim() || null, endsAt: input.endsAt.trim() || null };
}

export function buildTableRequest(name: string, capacity: string, notes = "") {
  const normalizedName = name.trim();
  if (!normalizedName) throw new Error("name est obligatoire.");
  const normalizedNotes = notes.trim();
  if (!capacity.trim()) return normalizedNotes ? { name: normalizedName, capacity: null, notes: normalizedNotes } : { name: normalizedName, capacity: null };
  const parsedCapacity = Number(capacity);
  if (!Number.isInteger(parsedCapacity) || parsedCapacity < 1) throw new Error("capacity doit être supérieur ou égal à 1.");
  return normalizedNotes ? { name: normalizedName, capacity: parsedCapacity, notes: normalizedNotes } : { name: normalizedName, capacity: parsedCapacity };
}

export function buildInvitationRequest(input: { qrValue: string; displayName: string; type: InvitationSummary["type"]; capacity: string; guestNames: string }) {
  const qrValue = input.qrValue.trim();
  const displayName = input.displayName.trim();
  const capacity = Number(input.capacity);
  if (!qrValue) throw new Error("qrValue est obligatoire.");
  if (!displayName) throw new Error("displayName est obligatoire.");
  if (!Number.isInteger(capacity) || capacity < 1) throw new Error("capacity doit être supérieur ou égal à 1.");
  return {
    qrValue,
    displayName,
    type: input.type,
    capacity,
    guests: input.guestNames.split(",").map((name) => name.trim()).filter(Boolean).map((name) => ({ name })),
  };
}

export function buildInvitationUpdateRequest(input: { displayName: string; type: InvitationSummary["type"]; capacity: string; guestNames: string; tableId?: string | null }) {
  const displayName = input.displayName.trim();
  const capacity = Number(input.capacity);
  if (!displayName) throw new Error("displayName est obligatoire.");
  if (!Number.isInteger(capacity) || capacity < 1) throw new Error("capacity doit être supérieur ou égal à 1.");
  return {
    displayName,
    type: input.type,
    capacity,
    tableId: input.tableId || null,
    guests: input.guestNames.split(",").map((name) => name.trim()).filter(Boolean).map((name) => ({ name })),
  };
}
