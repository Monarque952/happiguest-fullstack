export interface RefusalRequest {
  invitationId?: string | null;
  qrValue?: string | null;
  reason: string;
  deviceId?: string | null;
  clientRequestId?: string | null;
}

export interface RefusalResponse {
  refusalId: string;
  createdAt: string;
}
