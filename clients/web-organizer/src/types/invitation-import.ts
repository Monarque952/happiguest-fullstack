export interface InvitationImportPreviewRow {
  rowNumber: number;
  displayName: string | null;
  type: string | null;
  capacity: number | null;
  phone: string | null;
  notes: string | null;
  tableName: string | null;
  guestNames: string[];
  status: "VALID" | "DUPLICATE" | "INVALID" | string;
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

export interface InvitationImportCommitResult {
  batchId: string;
  importedCount: number;
}

export interface InvitationImportCommitApiResponse extends InvitationImportCommitResult {
  rows?: Array<{ rowNumber: number; invitationId?: string; unifiedQrUrl?: string | null }>;
}
