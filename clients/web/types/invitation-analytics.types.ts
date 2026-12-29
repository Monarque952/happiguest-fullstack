export interface InvitationAnalytics {
  invitationsTotal: number;
  invitationsWithUnifiedQr: number;
  invitationsWithGuestLink: number;
  rsvpPending: number;
  rsvpAccepted: number;
  rsvpDeclined: number;
  confirmedGuests: number;
  admittedPeople: number;
  refusedAttempts: number;
  importedBatches: number;
  quotaConsumed: number;
}

export interface PublicEventSettings {
  eventId: string;
  publicTitle: string | null;
  publicDescription: string | null;
  venue: string | null;
  practicalInformation: string | null;
  rsvpDeadline: string | null;
  dietaryPreferencesEnabled: boolean;
  accessibilityPreferencesEnabled: boolean;
  rsvpPolicy: 'NOT_REQUIRED' | 'OPTIONAL' | 'REQUIRED' | string;
  consentRequired: boolean;
  consentVersion: string | null;
}

export interface PublicEventSettingsRequest {
  rsvpPolicy: 'NOT_REQUIRED' | 'OPTIONAL' | 'REQUIRED';
  consentRequired: boolean;
  consentVersion: string | null;
}

export interface RsvpSummary {
  invitationsTotal: number;
  pending: number;
  accepted: number;
  declined: number;
  confirmedGuests: number;
}
