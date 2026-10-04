export type EventStatus = 'DRAFT' | 'ACTIVE' | 'ARCHIVED';

export type EventMembershipStatus = 'ACTIVE' | 'EXPIRED' | 'REVOKED';

export interface Event {
  id: string;
  organizationId: string;
  name: string;
  status: EventStatus;
  startsAt: string | null;
  endsAt: string | null;
}

export interface UpdateEventRequest {
  name: string;
  startsAt?: string | null;
  endsAt?: string | null;
}

export interface CreateEventRequest {
  name: string;
  startsAt?: string | null;
  endsAt?: string | null;
}

export interface EventMembership {
  id: string;
  eventId: string;
  eventName: string;
  organizationId: string;
  role: string;
  userId?: string;
  username?: string;
  displayName?: string;
  status: EventMembershipStatus;
  eventStatus?: EventStatus;
  operational?: boolean;
  expiresAt: string | null;
}

export interface CreateEventMembershipRequest {
  userId: string;
  role:
    | 'ORG_ADMIN'
    | 'EVENT_OWNER'
    | 'EVENT_MANAGER'
    | 'SUPERVISOR'
    | 'CHECKIN_AGENT'
    | 'VENDOR'
    | 'GUEST';
  expiresAt?: string | null;
}

export interface UpdateEventMembershipRequest {
  role:
    | 'ORG_ADMIN'
    | 'EVENT_OWNER'
    | 'EVENT_MANAGER'
    | 'SUPERVISOR'
    | 'CHECKIN_AGENT'
    | 'VENDOR'
    | 'GUEST';
  expiresAt?: string | null;
}
