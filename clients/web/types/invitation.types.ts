export type InvitationType = 'SINGLE' | 'COUPLE' | 'GROUP';

export type InvitationStatus =
  | 'ACTIVE'
  | 'PARTIALLY_USED'
  | 'USED'
  | 'BLOCKED'
  | 'CANCELLED';

export interface Guest {
  id: string;
  name: string;
}

export interface GuestInput {
  id?: string | null;
  name: string;
}

export interface Invitation {
  id: string;
  qrValue: string | null;
  displayName: string;
  type: InvitationType;
  capacity: number;
  admittedCount: number;
  remainingCount: number;
  tableId: string | null;
  tableName: string | null;
  phone: string | null;
  notes: string | null;
  status: InvitationStatus;
  guests: Guest[];
}

export interface CreateInvitationRequest {
  qrValue: string;
  displayName: string;
  type: InvitationType;
  capacity: number;
  tableId?: string | null;
  phone?: string | null;
  notes?: string | null;
  guests?: GuestInput[];
}

export interface UpdateInvitationRequest {
  displayName: string;
  type: InvitationType;
  capacity: number;
  tableId?: string | null;
  phone?: string | null;
  notes?: string | null;
  guests?: GuestInput[];
}

export interface ResolveQrRequest {
  qrValue: string;
}

export interface StatusReasonRequest {
  reason: string;
}
