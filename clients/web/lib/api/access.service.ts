import { apiClient } from '@/lib/api/client';
import {
  AccessCheckInRequest,
  AccessCheckInResult,
  AccessDecision,
  AccessSession,
  AccessResolveRequest,
  AccessZone,
} from '@/types/access.types';

const accessPath = (eventId: string) => `/events/${eventId}/access`;

export const accessService = {
  async getZones(eventId: string): Promise<AccessZone[]> {
    const response = await apiClient.request<AccessZone[]>(`${accessPath(eventId)}/zones`, {
      method: 'GET',
    });
    return response.data || [];
  },

  async getSessions(eventId: string): Promise<AccessSession[]> {
    const response = await apiClient.request<AccessSession[]>(`/events/${eventId}/sessions`, {
      method: 'GET',
    });
    return response.data || [];
  },

  async resolveQr(eventId: string, payload: AccessResolveRequest): Promise<AccessDecision> {
    const response = await apiClient.request<AccessDecision>(`${accessPath(eventId)}/resolve-qr`, {
      method: 'POST',
      body: JSON.stringify(payload),
    });
    return response.data;
  },

  async checkIn(
    eventId: string,
    payload: AccessCheckInRequest,
    idempotencyKey: string
  ): Promise<AccessCheckInResult> {
    const response = await apiClient.request<AccessCheckInResult>(`${accessPath(eventId)}/check-in`, {
      method: 'POST',
      body: JSON.stringify(payload),
      idempotencyKey,
    });
    return response.data;
  },
};
