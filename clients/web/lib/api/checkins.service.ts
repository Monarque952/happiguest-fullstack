import { apiClient } from '@/lib/api/client';
import {
  CheckInHistory,
  CheckInRequest,
  CheckInResponse,
  ReverseRequest,
} from '@/types/checkin.types';
import { PaginatedResult, PaginationParams } from '@/types/pagination.types';

export interface CheckInFilterParams extends PaginationParams {
  agentId?: string;
}

export const checkinsService = {
  async getCheckIns(
    params: CheckInFilterParams = {}
  ): Promise<PaginatedResult<CheckInHistory>> {
    const res = await apiClient.request<CheckInHistory[]>('/check-ins', {
      method: 'GET',
      query: {
        page: params.page,
        size: params.size,
        agentId: params.agentId,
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

  async recordCheckIn(
    payload: CheckInRequest,
    idempotencyKey?: string
  ): Promise<CheckInResponse> {
    const res = await apiClient.request<CheckInResponse>('/check-ins', {
      method: 'POST',
      body: JSON.stringify(payload),
      idempotencyKey,
    });
    return res.data;
  },

  async reverseCheckIn(id: string, reason: string): Promise<void> {
    const body: ReverseRequest = { reason };
    await apiClient.request(`/check-ins/${id}/reverse`, {
      method: 'POST',
      body: JSON.stringify(body),
    });
  },
};
