import type { InvitationSummary } from "./api";

export function buildEventRequest(name: string, startsAt: string, endsAt: string) {
  const normalizedName = name.trim();
  if (!normalizedName) throw new Error("name est obligatoire.");
  const date = (value: string) => value.trim() ? `${value.trim()}T00:00:00Z` : null;
  return { name: normalizedName, startsAt: date(startsAt), endsAt: date(endsAt) };
}

export function buildMembershipRequest(userId: string, role: string) {
  const normalized = userId.trim();
  if (!normalized) throw new Error("userId est obligatoire.");
  return { userId: normalized, role };
}

export function buildTableRequest(name: string, capacity: string) {
  const normalizedName = name.trim();
  if (!normalizedName) throw new Error("name est obligatoire.");
  if (!capacity.trim()) return { name: normalizedName, capacity: null };
  const parsedCapacity = Number(capacity);
  if (!Number.isInteger(parsedCapacity) || parsedCapacity < 1) throw new Error("capacity doit être supérieur ou égal à 1.");
  return { name: normalizedName, capacity: parsedCapacity };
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

export function buildInvitationUpdate(input: { displayName: string; type: InvitationSummary["type"]; capacity: string; tableId: string; phone: string; notes: string; guests: Array<{ id?: string; name: string }> }) {
  const displayName = input.displayName.trim();
  const capacity = Number(input.capacity);
  if (!displayName) throw new Error("displayName est obligatoire.");
  if (!Number.isInteger(capacity) || capacity < 1) throw new Error("capacity doit être supérieur ou égal à 1.");
  return {
    displayName,
    type: input.type,
    capacity,
    tableId: input.tableId.trim() || null,
    phone: input.phone.trim() || null,
    notes: input.notes.trim() || null,
    guests: input.guests.map((guest) => ({ ...(guest.id ? { id: guest.id } : {}), name: guest.name.trim() })).filter((guest) => guest.name),
  };
}
