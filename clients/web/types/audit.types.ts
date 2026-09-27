export interface Audit {
  id: string;
  actorUserId: string | null;
  actorDisplayName: string | null;
  action: string;
  entityType: string | null;
  entityId: string | null;
  invitationName: string | null;
  description: string;
  metadata: string;
  requestId: string;
  createdAt: string;
}
