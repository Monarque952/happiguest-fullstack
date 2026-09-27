import { apiClient } from '@/lib/api/client';
import {
  CreateEventMembershipRequest,
  CreateEventRequest,
  Event,
  EventMembership,
} from '@/types/event.types';
import { CreateOrganizationRequest, Organization } from '@/types/organization.types';

export const eventsService = {
  async getEventById(id: string): Promise<Event> {
    const res = await apiClient.request<Event>(`/events/${id}`, {
      method: 'GET',
    });
    return res.data;
  },

  async archiveEvent(id: string): Promise<Event> {
    const res = await apiClient.request<Event>(`/events/${id}/archive`, {
      method: 'POST',
    });
    return res.data;
  },

  async restoreEvent(id: string): Promise<Event> {
    const res = await apiClient.request<Event>(`/events/${id}/restore`, {
      method: 'POST',
    });
    return res.data;
  },

  async getEventMemberships(eventId: string): Promise<EventMembership[]> {
    const res = await apiClient.request<EventMembership[]>(
      `/events/${eventId}/memberships`,
      {
        method: 'GET',
      }
    );
    return res.data || [];
  },

  async addEventMembership(
    eventId: string,
    payload: CreateEventMembershipRequest
  ): Promise<EventMembership> {
    const res = await apiClient.request<EventMembership>(
      `/events/${eventId}/memberships`,
      {
        method: 'POST',
        body: JSON.stringify(payload),
      }
    );
    return res.data;
  },

  async revokeEventMembership(
    eventId: string,
    membershipId: string
  ): Promise<EventMembership> {
    const res = await apiClient.request<EventMembership>(
      `/events/${eventId}/memberships/${membershipId}/revoke`,
      {
        method: 'POST',
      }
    );
    return res.data;
  },

  async getOrganizationEvents(organizationId: string): Promise<Event[]> {
    const res = await apiClient.request<Event[]>(
      `/organizations/${organizationId}/events`,
      {
        method: 'GET',
      }
    );
    return res.data || [];
  },

  async createEvent(
    organizationId: string,
    payload: CreateEventRequest
  ): Promise<Event> {
    const res = await apiClient.request<Event>(
      `/organizations/${organizationId}/events`,
      {
        method: 'POST',
        body: JSON.stringify(payload),
      }
    );
    return res.data;
  },

  async createOrganization(payload: CreateOrganizationRequest): Promise<Organization> {
    const res = await apiClient.request<Organization>('/organizations', {
      method: 'POST',
      body: JSON.stringify(payload),
    });
    return res.data;
  },

  async getOrganization(organizationId: string): Promise<Organization> {
    const res = await apiClient.request<Organization>(
      `/organizations/${organizationId}`,
      {
        method: 'GET',
      }
    );
    return res.data;
  },
};
