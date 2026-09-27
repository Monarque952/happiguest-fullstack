import { apiFetch, type EventMembership, type OrganizerUser } from "./api";

export interface SessionPayload {
  user: OrganizerUser;
}

export async function getSession(): Promise<SessionPayload> {
  return apiFetch<SessionPayload>("/api/v1/auth/me");
}

export async function getEventMemberships(): Promise<EventMembership[]> {
  return apiFetch<EventMembership[]>("/api/v1/me/events");
}
