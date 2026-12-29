export interface InvitationImportPreviewRow {
  rowNumber: number;
  displayName: string;
  type: string;
  capacity: number | null;
  phone: string | null;
  notes: string | null;
  tableName: string | null;
  guestNames: string[];
  status: 'VALID' | 'DUPLICATE' | 'INVALID' | string;
  issues: string[];
}

export interface InvitationImportPreview {
  schemaVersion: number;
  totalRows: number;
  validRows: number;
  duplicateRows: number;
  invalidRows: number;
  rows: InvitationImportPreviewRow[];
}

export interface InvitationImportCommitRequest {
  idempotencyKey: string;
  csv: string;
}

interface InvitationImportCommitResponse {
  batchId: string;
  importedCount: number;
  rows: Array<{
    rowNumber: number;
    invitationId: string;
    unifiedQrUrl: string;
  }>;
}

export interface InvitationImportCommitResult {
  batchId: string;
  importedCount: number;
}

export type InvitationImportApiResponse = InvitationImportCommitResponse;
