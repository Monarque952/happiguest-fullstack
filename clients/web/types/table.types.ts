export interface Table {
  id: string;
  name: string;
  capacity: number | null;
  notes: string | null;
  invitationCount: number;
  assignedGuestsCount: number;
}

export interface TableRequest {
  name: string;
  capacity?: number | null;
  notes?: string | null;
}
