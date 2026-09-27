import { apiClient } from '@/lib/api/client';
import { RefusalRequest, RefusalResponse } from '@/types/refusal.types';

export const refusalsService = {
  async recordRefusal(
    payload: RefusalRequest,
    idempotencyKey?: string
  ): Promise<RefusalResponse> {
    const res = await apiClient.request<RefusalResponse>('/access-refusals', {
      method: 'POST',
      body: JSON.stringify(payload),
      idempotencyKey,
    });
    return res.data;
  },
};
