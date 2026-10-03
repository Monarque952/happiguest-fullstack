export type OrganizationStatus = 'ACTIVE' | 'ARCHIVED';

export interface Organization {
  id: string;
  name: string;
  slug: string;
  status: OrganizationStatus;
  archivedAt: string | null;
}

export interface CreateOrganizationRequest {
  name: string;
  slug: string;
}

export interface UpdateOrganizationRequest {
  name: string;
  slug: string;
}
