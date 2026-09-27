import { apiClient } from '@/lib/api/client';
import {
  CreateInvitationRequest,
  Invitation,
  ResolveQrRequest,
  StatusReasonRequest,
  UpdateInvitationRequest,
} from '@/types/invitation.types';
import { PaginatedResult, PaginationParams } from '@/types/pagination.types';

export interface InvitationFilterParams extends PaginationParams {
  query?: string;
}

export const invitationsService = {
  async getInvitations(
    params: InvitationFilterParams = {}
  ): Promise<PaginatedResult<Invitation>> {
    const res = await apiClient.request<Invitation[]>('/invitations', {
      method: 'GET',
      query: {
        query: params.query,
        page: params.page,
        size: params.size,
      },
    });

    return {
      data: res.data || [],
      pagination: res.pagination || {
        page: params.page || 0,
        pageSize: params.size || res.data?.length || 0,
        hasNext: false,
      },
    };
  },

  async getInvitationById(id: string): Promise<Invitation> {
    const res = await apiClient.request<Invitation>(`/invitations/${id}`, {
      method: 'GET',
    });
    return res.data;
  },

  async createInvitation(
    payload: CreateInvitationRequest
  ): Promise<Invitation> {
    const res = await apiClient.request<Invitation>('/invitations', {
      method: 'POST',
      body: JSON.stringify(payload),
    });
    return res.data;
  },

  async updateInvitation(
    id: string,
    payload: UpdateInvitationRequest
  ): Promise<Invitation> {
    const res = await apiClient.request<Invitation>(`/invitations/${id}`, {
      method: 'PATCH',
      body: JSON.stringify(payload),
    });
    return res.data;
  },

  async blockInvitation(
    id: string,
    reason: string
  ): Promise<Invitation> {
    const body: StatusReasonRequest = { reason };
    const res = await apiClient.request<Invitation>(`/invitations/${id}/block`, {
      method: 'POST',
      body: JSON.stringify(body),
    });
    return res.data;
  },

  async unblockInvitation(
    id: string,
    reason: string
  ): Promise<Invitation> {
    const body: StatusReasonRequest = { reason };
    const res = await apiClient.request<Invitation>(`/invitations/${id}/unblock`, {
      method: 'POST',
      body: JSON.stringify(body),
    });
    return res.data;
  },

  async cancelInvitation(
    id: string,
    reason: string
  ): Promise<void> {
    const body: StatusReasonRequest = { reason };
    await apiClient.request(`/invitations/${id}/cancel`, {
      method: 'POST',
      body: JSON.stringify(body),
    });
  },

  async resolveQr(qrValue: string): Promise<Invitation> {
    const body: ResolveQrRequest = { qrValue };
    const res = await apiClient.request<Invitation>('/invitations/resolve', {
      method: 'POST',
      body: JSON.stringify(body),
    });
    return res.data;
  },
};
