import { apiFetch } from "./api";
import type {
  InvitationImportCommitApiResponse,
  InvitationImportCommitResult,
  InvitationImportPreview,
} from "@/types/invitation-import";

const importPath = (eventId: string) => `/api/v1/events/${eventId}/invitations/import`;

export const organizerInvitationImport = {
  async preview(eventId: string, csv: string): Promise<InvitationImportPreview> {
    return apiFetch<InvitationImportPreview>(`${importPath(eventId)}/preview`, {
      method: "POST",
      headers: { "Content-Type": "text/csv" },
      body: csv,
    }, { eventId });
  },

  async commit(eventId: string, csv: string, idempotencyKey: string): Promise<InvitationImportCommitResult> {
    const response = await apiFetch<InvitationImportCommitApiResponse>(`${importPath(eventId)}/commit`, {
      method: "POST",
      headers: { "Content-Type": "application/json", "Idempotency-Key": idempotencyKey },
      body: JSON.stringify({ idempotencyKey, csv }),
    }, { eventId });

    return { batchId: response.batchId, importedCount: response.importedCount };
  },
};
