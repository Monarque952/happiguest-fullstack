import { apiClient } from '@/lib/api/client';
import {
  CreateEventMembershipRequest,
  CreateEventRequest,
  Event,
  EventMembership,
  UpdateEventMembershipRequest,
  UpdateEventRequest,
} from '@/types/event.types';
import {
  CreateOrganizationRequest,
  Organization,
  UpdateOrganizationRequest,
} from '@/types/organization.types';

export const eventsService = {
  async updateEvent(id: string, payload: UpdateEventRequest): Promise<Event> {
    const res = await apiClient.request<Event>(`/events/${id}`, {
      method: 'PATCH',
      body: JSON.stringify(payload),
    });
    return res.data;
  },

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

  async publishEvent(id: string): Promise<Event> {
    const res = await apiClient.request<Event>(`/events/${id}/publish`, {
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

  async updateEventMembership(
    eventId: string,
    membershipId: string,
    payload: UpdateEventMembershipRequest
  ): Promise<EventMembership> {
    const res = await apiClient.request<EventMembership>(
      `/events/${eventId}/memberships/${membershipId}`,
      {
        method: 'PATCH',
        body: JSON.stringify(payload),
      }
    );
    return res.data;
  },

  async restoreEventMembership(
    eventId: string,
    membershipId: string
  ): Promise<EventMembership> {
    const res = await apiClient.request<EventMembership>(
      `/events/${eventId}/memberships/${membershipId}/restore`,
      { method: 'POST' }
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

  async getOrganizations(): Promise<Organization[]> {
    const res = await apiClient.request<Organization[]>('/organizations', {
      method: 'GET',
    });
    return res.data || [];
  },

  async updateOrganization(
    organizationId: string,
    payload: UpdateOrganizationRequest
  ): Promise<Organization> {
    const res = await apiClient.request<Organization>(
      `/organizations/${organizationId}`,
      {
        method: 'PATCH',
        body: JSON.stringify(payload),
      }
    );
    return res.data;
  },

  async archiveOrganization(organizationId: string): Promise<Organization> {
    const res = await apiClient.request<Organization>(
      `/organizations/${organizationId}/archive`,
      { method: 'POST' }
    );
    return res.data;
  },

  async restoreOrganization(organizationId: string): Promise<Organization> {
    const res = await apiClient.request<Organization>(
      `/organizations/${organizationId}/restore`,
      { method: 'POST' }
    );
    return res.data;
  },
};
