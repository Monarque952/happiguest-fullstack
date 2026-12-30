import { appPath } from "./runtime";

export type ApiErrorCode =
  | "UNAUTHORIZED"
  | "FORBIDDEN"
  | "NOT_FOUND"
  | "VALIDATION_ERROR"
  | "NETWORK_ERROR"
  | "INTERNAL_ERROR"
  | string;

export class OrganizerApiError extends Error {
  constructor(
    public readonly code: ApiErrorCode,
    message: string,
    public readonly status = 0,
    public readonly requestId?: string,
  ) {
    super(message);
    this.name = "OrganizerApiError";
  }
}

export function buildApiHeaders(context: { eventId?: string; requestId?: string } = {}): Headers {
  const headers = new Headers({ Accept: "application/json" });
  if (context.eventId) headers.set("X-Event-ID", context.eventId);
  if (context.requestId) headers.set("X-Request-ID", context.requestId);
  return headers;
}

export async function toApiError(response: Response): Promise<OrganizerApiError> {
  try {
    const payload = await response.json() as { error?: { code?: string; message?: string; requestId?: string } };
    return new OrganizerApiError(
      payload.error?.code ?? "INTERNAL_ERROR",
      payload.error?.message ?? `La requête a échoué (${response.status}).`,
      response.status,
      payload.error?.requestId,
    );
  } catch {
    return new OrganizerApiError("INTERNAL_ERROR", `La requête a échoué (${response.status}).`, response.status);
  }
}

export async function apiFetch<T>(path: string, init: RequestInit = {}, context: { eventId?: string; requestId?: string } = {}): Promise<T> {
  const headers = buildApiHeaders(context);
  new Headers(init.headers).forEach((value, key) => headers.set(key, value));
  let response: Response;
  try {
    response = await fetch(appPath(`/api/backend${path}`), { ...init, headers });
    if (response.status === 401) {
      const refreshed = await fetch(appPath("/api/auth/refresh"), { method: "POST" });
      if (refreshed.ok) response = await fetch(appPath(`/api/backend${path}`), { ...init, headers });
    }
  } catch {
    throw new OrganizerApiError("NETWORK_ERROR", "Le service est momentanément indisponible.");
  }

  if (!response.ok) throw await toApiError(response);
  if (response.status === 204) return undefined as T;
  return response.json() as Promise<T>;
}

export interface OrganizerUser {
  id: string;
  username: string;
  displayName: string;
  role: string;
  active: boolean;
  mustChangePassword: boolean;
}

export interface EventMembership {
  id: string;
  eventId: string;
  eventName?: string;
  organizationId: string;
  organizationName?: string | null;
  userId: string;
  username?: string | null;
  displayName?: string | null;
  role: string;
  status: "ACTIVE" | "EXPIRED" | "REVOKED";
  eventStatus?: "DRAFT" | "ACTIVE" | "ARCHIVED";
  operational?: boolean;
  expiresAt?: string | null;
}

export interface EventDetails {
  id: string;
  organizationId: string;
  name: string;
  status: "DRAFT" | "ACTIVE" | "ARCHIVED";
  startsAt?: string | null;
  endsAt?: string | null;
}

export interface Venue {
  id: string;
  organizationId: string;
  name: string;
  addressLine?: string | null;
  city?: string | null;
  country: string;
  notes?: string | null;
}

export interface EventSession {
  id: string;
  eventId: string;
  organizationId: string;
  venueId?: string | null;
  name: string;
  startsAt: string;
  endsAt: string;
  status: "SCHEDULED" | "CANCELLED";
}

export interface UpdateEventRequest {
  name: string;
  startsAt?: string | null;
  endsAt?: string | null;
}

export interface UpdateMembershipRequest {
  role: string;
  expiresAt?: string | null;
}

export interface DashboardStatistics {
  invitationsTotal: number;
  peopleExpected: number;
  peopleAdmitted: number;
  peopleRemaining: number;
  invitationsActive: number;
  invitationsPartiallyUsed: number;
  invitationsUsed: number;
  invitationsBlocked: number;
  invitationsCancelled: number;
  refusedAttempts: number;
}

export interface Page<T> {
  items: T[];
  page: number;
  size: number;
  hasNext: boolean;
}

export interface InvitationSummary {
  id: string;
  displayName: string;
  type: "SINGLE" | "COUPLE" | "GROUP";
  capacity: number;
  admittedCount: number;
  remainingCount: number;
  tableId?: string | null;
  tableName?: string | null;
  status: "ACTIVE" | "PARTIALLY_USED" | "USED" | "BLOCKED" | "CANCELLED";
  guests: Array<{ id: string; name: string }>;
}

export interface EventTable {
  id: string;
  name: string;
  capacity?: number | null;
  notes?: string | null;
  invitationCount: number;
  assignedGuestsCount: number;
}

export interface PublicGuestLinkResponse {
  accessId: string;
  url: string;
}

export interface PublicEventSettingsView {
  eventId: string;
  publicTitle?: string | null;
  publicDescription?: string | null;
  venue?: string | null;
  practicalInformation?: string | null;
  rsvpDeadline?: string | null;
  dietaryPreferencesEnabled: boolean;
  accessibilityPreferencesEnabled: boolean;
  rsvpPolicy: "OPTIONAL" | "REQUIRED" | "RSVP_NOT_REQUIRED" | string;
  consentRequired: boolean;
  consentVersion?: string | null;
}

export interface PublicRsvpSummary {
  invitationsTotal: number;
  pending: number;
  accepted: number;
  declined: number;
  confirmedGuests: number;
}

export interface CommerceOffer {
  version: number;
  sku: string;
  country: string;
  currency: string;
  unitMinor: number;
  minQty: number;
  maxQty: number;
  discountBps: number;
  taxBps: number;
  reservationRequired: boolean;
}

export interface CommerceQuote {
  id: string;
  sku: string;
  currency: string;
  quantity: number;
  unitMinor: number;
  discountMinor: number;
  taxMinor: number;
  totalMinor: number;
  expiresAt: string;
}

export interface FairScaleOrderCheckoutResponse {
  billingId: string;
  organizationId: string;
  orderRef: string;
  amountMinor: string;
  currency: string;
  status: string;
  fairscaleInvoiceId: string;
  fairscalePaymentIntentId: string;
}

export interface FairScaleBillingSummary {
  billingId: string;
  planCode: string;
  billingPeriod: string;
  amountMinor: string;
  currency: string;
  status: string;
  createdAt: string;
}

export interface AccessGate {
  id: string;
  zoneId: string;
  name: string;
  status: "ACTIVE" | "INACTIVE";
}

export interface AccessZone {
  id: string;
  eventId: string;
  name: string;
  status: "ACTIVE" | "INACTIVE";
  gates: AccessGate[];
}

export interface AccessDecision {
  decision: "ADMIT" | "DENY" | "REVIEW";
  invitationId?: string | null;
  displayName?: string | null;
  invitationStatus?: string | null;
  rsvpStatus?: string | null;
  capacity?: number | null;
  admittedCount?: number | null;
  remainingCount?: number | null;
  ticketId?: string | null;
  credentialType?: string | null;
  reason?: string | null;
}

export interface TicketCategory { id: string; eventId: string; code: string; name: string; kind: string; currency: string; priceMinor: number; capacity?: number | null; reservedCount: number; issuedCount: number; saleStartsAt?: string | null; saleEndsAt?: string | null; status: string; transferPolicy: string; }
export interface Ticket { id: string; categoryId: string; publicReference: string; status: string; issuedAt: string; credentialUrl?: string | null; }
export interface TicketOrder { id: string; eventId: string; status: string; currency: string; totalMinor: number; expiresAt?: string | null; tickets: Ticket[]; }
export interface EventTask { id: string; eventId: string; title: string; description?: string | null; status: string; priority: string; dueAt?: string | null; assigneeUserId?: string | null; }
export interface EventProvider { id: string; eventId: string; name: string; category: string; contactName?: string | null; contactPhone?: string | null; contactEmail?: string | null; status: string; notes?: string | null; }
export interface EventResource { id: string; eventId: string; name: string; kind: string; capacity: number; currency: string; unitCostMinor: number; status: string; }
export interface OperationsSummary { tasksTodo: number; tasksInProgress: number; tasksDone: number; providersConfirmed: number; activeResources: number; reservationsRequested: number; reservationsConfirmed: number; ticketsIssued: number; ticketsUsed: number; ticketsRevoked: number; }
