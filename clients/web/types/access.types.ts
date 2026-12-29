import { CheckInResponse } from './checkin.types';

export interface AccessGate {
  id: string;
  zoneId: string;
  name: string;
  status: string;
}

export interface AccessZone {
  id: string;
  eventId: string;
  name: string;
  status: string;
  gates: AccessGate[];
}

export interface AccessSession {
  id: string;
  eventId: string;
  organizationId: string;
  venueId?: string | null;
  name: string;
  startsAt: string;
  endsAt: string;
  status: 'SCHEDULED' | 'CANCELLED' | string;
}

export interface AccessResolveRequest {
  qrContent: string;
  sessionId?: string | null;
  gateId?: string | null;
}

export interface AccessDecision {
  decision: 'ADMIT' | 'DENY' | 'REVIEW' | string;
  invitationId?: string | null;
  displayName?: string | null;
  invitationStatus?: string | null;
  rsvpStatus?: string | null;
  capacity?: number | null;
  admittedCount?: number | null;
  remainingCount?: number | null;
  reason?: string | null;
  ticketId?: string | null;
  credentialType?: string | null;
}

export interface AccessCheckInRequest extends AccessResolveRequest {
  persons: number;
  deviceId?: string | null;
  clientRequestId?: string | null;
}

export type AccessCheckInResult = CheckInResponse & {
  ticketId?: string;
  status?: string;
};
