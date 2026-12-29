import { apiClient } from '@/lib/api/client';
import {
  InvitationAnalytics,
  PublicEventSettings,
  PublicEventSettingsRequest,
  RsvpSummary,
} from '@/types/invitation-analytics.types';

export const invitationAnalyticsService = {
  async getAnalytics(eventId: string): Promise<InvitationAnalytics> {
    const response = await apiClient.request<InvitationAnalytics>(
      `/events/${eventId}/invitations/analytics`,
      { method: 'GET' },
    );
    return response.data;
  },

  async getRsvpSummary(eventId: string): Promise<RsvpSummary> {
    const response = await apiClient.request<RsvpSummary>(
      `/events/${eventId}/rsvp-summary`,
      { method: 'GET' },
    );
    return response.data;
  },

  async getPublicSettings(eventId: string): Promise<PublicEventSettings> {
    const response = await apiClient.request<PublicEventSettings>(
      `/events/${eventId}/public-settings`,
      { method: 'GET' },
    );
    return response.data;
  },

  async updatePublicSettings(
    eventId: string,
    request: PublicEventSettingsRequest,
  ): Promise<PublicEventSettings> {
    const response = await apiClient.request<PublicEventSettings>(
      `/events/${eventId}/public-settings`,
      {
        method: 'PATCH',
        body: JSON.stringify(request),
      },
    );
    return response.data;
  },
};
