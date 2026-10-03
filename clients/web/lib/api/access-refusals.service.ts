import { apiClient } from '@/lib/api/client';
import { AccessRefusal } from '@/types/access-refusal.types';
import { PaginatedResult, PaginationParams } from '@/types/pagination.types';

export interface AccessRefusalFilterParams extends PaginationParams {
  eventId?: string;
}

export const accessRefusalsService = {
  async getHistory(
    params: AccessRefusalFilterParams = {}
  ): Promise<PaginatedResult<AccessRefusal>> {
    const res = await apiClient.request<AccessRefusal[]>('/access-refusals', {
      method: 'GET',
      query: {
        page: params.page,
        size: params.size,
        eventId: params.eventId,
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
};
