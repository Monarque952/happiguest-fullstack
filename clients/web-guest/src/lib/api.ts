export interface PublicGuest { id: string; name: string; }
export interface PublicSessionView { id: string; name: string; startsAt: string; endsAt: string; status: "SCHEDULED" | "CANCELLED"; venue?: string | null; address?: string | null; city?: string | null; }
export interface PublicInvitationView {
  accessId: string;
  event: { name: string; title?: string | null; description?: string | null; startsAt?: string | null; endsAt?: string | null; venue?: string | null; practicalInformation?: string | null; rsvpDeadline?: string | null; dietaryPreferencesEnabled: boolean; accessibilityPreferencesEnabled: boolean; rsvpPolicy: "NOT_REQUIRED" | "OPTIONAL" | "REQUIRED"; consentRequired: boolean; consentVersion?: string | null; rsvpClosed: boolean; };
  displayName: string;
  capacity: number;
  guests: PublicGuest[];
  status: "PENDING" | "ACCEPTED" | "DECLINED";
  confirmedGuestIds: string[];
  preferences: Record<string, string>;
  sessions: PublicSessionView[];
}
export interface PublicRsvpResponse { accessId: string; status: "PENDING" | "ACCEPTED" | "DECLINED"; confirmedGuestIds: string[]; preferences: Record<string, string>; version: number; consentGiven?: boolean; consentVersion?: string | null; }
export interface PublicTicketView { eventId: string; eventName: string; categoryName: string; publicReference: string; status: "ISSUED" | "USED" | string; issuedAt: string; holderName?: string | null; }

export class GuestApiError extends Error {
  constructor(public readonly code: string, message: string, public readonly status: number) { super(message); this.name = "GuestApiError"; }
}

export async function guestFetch<T>(path: string, init: RequestInit = {}, token?: string): Promise<T> {
  const headers = new Headers(init.headers);
  headers.set("Accept", "application/json");
  if (init.body && !headers.has("Content-Type")) headers.set("Content-Type", "application/json");
  if (token) headers.set("Authorization", `Bearer ${token}`);
  let response: Response;
  try { response = await fetch(`/api/backend${path}`, { ...init, headers, cache: "no-store" }); } catch { throw new GuestApiError("NETWORK_ERROR", "Le service est momentanément indisponible.", 0); }
  if (!response.ok) {
    try { const payload = await response.json() as { error?: { code?: string; message?: string } }; throw new GuestApiError(payload.error?.code ?? "INTERNAL_ERROR", payload.error?.message ?? "La requête a échoué.", response.status); } catch (caught) { if (caught instanceof GuestApiError) throw caught; throw new GuestApiError("INTERNAL_ERROR", "La requête a échoué.", response.status); }
  }
  return response.json() as Promise<T>;
}
