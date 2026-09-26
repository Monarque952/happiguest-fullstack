export type Role = "AGENT" | "SUPERVISOR" | "ADMIN";
export type InvitationType = "SINGLE" | "COUPLE" | "GROUP";
export type InvitationStatus = "ACTIVE" | "PARTIALLY_USED" | "USED" | "BLOCKED" | "CANCELLED";

export interface User {
  id: string;
  username: string;
  displayName: string;
  role: Role;
  active: boolean;
  mustChangePassword: boolean;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  accessTokenExpiresAt: string;
  user: User;
}

export interface Guest {
  id: string;
  invitationId?: string;
  name: string;
}

export interface Invitation {
  id: string;
  qrValue?: string | null;
  displayName: string;
  type: InvitationType;
  capacity: number;
  admittedCount: number;
  remainingCount: number;
  tableId?: string | null;
  tableName?: string | null;
  phone?: string | null;
  notes?: string | null;
  status: InvitationStatus;
  guests: Guest[];
}

export interface Table {
  id: string;
  name: string;
  capacity?: number | null;
  notes?: string | null;
  invitationCount: number;
  assignedGuestsCount: number;
}

export interface CheckInResponse {
  checkInId: string;
  invitationId: string;
  persons: number;
  admittedCount: number;
  remainingCount: number;
  invitationStatus: InvitationStatus;
  createdAt: string;
}

export interface RefusalResponse {
  refusalId: string;
  createdAt: string;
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

export interface PageMetadata {
  page: number;
  size: number;
  hasNext: boolean;
}

export interface Page<T> {
  items: T[];
  page: PageMetadata;
}

export interface ApiErrorEnvelope {
  error: {
    code: string;
    message: string;
    requestId: string;
    details?: Record<string, string>;
  };
}
