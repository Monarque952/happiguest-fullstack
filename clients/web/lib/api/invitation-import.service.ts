import { apiClient } from '@/lib/api/client';
import {
  InvitationImportApiResponse,
  InvitationImportCommitRequest,
  InvitationImportCommitResult,
  InvitationImportPreview,
} from '@/types/invitation-import.types';

export const invitationImportService = {
  async preview(eventId: string, csv: string): Promise<InvitationImportPreview> {
    const response = await apiClient.request<InvitationImportPreview>(
      `/events/${eventId}/invitations/import/preview`,
      {
        method: 'POST',
        headers: { 'Content-Type': 'text/csv; charset=utf-8' },
        body: csv,
      },
    );
    return response.data;
  },

  async commit(
    eventId: string,
    request: InvitationImportCommitRequest,
  ): Promise<InvitationImportCommitResult> {
    const response = await apiClient.request<InvitationImportApiResponse>(
      `/events/${eventId}/invitations/import/commit`,
      {
        method: 'POST',
        body: JSON.stringify(request),
        idempotencyKey: request.idempotencyKey,
      },
    );

    // The API returns sensitive credential URLs for authorized issuance. They
    // are intentionally discarded at the service boundary and never rendered,
    // logged or stored by this portal.
    return {
      batchId: response.data.batchId,
      importedCount: response.data.importedCount,
    };
  },
};
