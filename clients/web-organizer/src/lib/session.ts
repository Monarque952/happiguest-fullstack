import { apiFetch, type EventMembership, type OrganizerUser } from "./api";

export interface SessionPayload {
  user: OrganizerUser;
}

export function normalizeSessionUser(payload: OrganizerUser | SessionPayload): OrganizerUser {
  return "user" in payload ? payload.user : payload;
}

export async function getSession(): Promise<SessionPayload> {
  const payload = await apiFetch<OrganizerUser | SessionPayload>("/api/v1/auth/me");
  return { user: normalizeSessionUser(payload) };
}

export async function getEventMemberships(): Promise<EventMembership[]> {
  return apiFetch<EventMembership[]>("/api/v1/me/events");
}
