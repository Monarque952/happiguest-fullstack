export interface CheckInRequest {
  invitationId: string;
  persons: number;
  deviceId?: string | null;
  clientRequestId?: string | null;
}

export interface CheckInResponse {
  checkInId: string;
  invitationId: string;
  persons: number;
  admittedCount: number;
  remainingCount: number;
  invitationStatus: string;
  createdAt: string;
}

export interface CheckInHistory {
  id: string;
  invitationId: string;
  persons: number;
  agentUserId: string;
  createdAt: string;
  reversedAt: string | null;
  reverseReason: string | null;
  invitationName: string | null;
  agentName: string | null;
  tableName: string | null;
}

export interface ReverseRequest {
  reason: string;
}
