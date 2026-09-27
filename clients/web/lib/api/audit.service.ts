import { apiClient } from '@/lib/api/client';
import { Audit } from '@/types/audit.types';
import { PaginatedResult, PaginationParams } from '@/types/pagination.types';

export interface AuditFilterParams extends PaginationParams {
  action?: string;
}

export const auditService = {
  async getAuditLogs(
    params: AuditFilterParams = {}
  ): Promise<PaginatedResult<Audit>> {
    const res = await apiClient.request<Audit[]>('/audit', {
      method: 'GET',
      query: {
        page: params.page,
        size: params.size,
        action: params.action,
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
