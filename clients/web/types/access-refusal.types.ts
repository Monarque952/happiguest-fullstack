export interface AccessRefusal {
  id: string;
  invitationId: string | null;
  eventId: string | null;
  qrFingerprint: string | null;
  reason: string;
  agentUserId: string;
  agentName: string | null;
  deviceId: string | null;
  createdAt: string;
}
