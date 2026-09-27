import { apiClient } from '@/lib/api/client';
import { DashboardStatistics } from '@/types/statistics.types';

export const statisticsService = {
  async getDashboardStatistics(): Promise<DashboardStatistics> {
    const res = await apiClient.request<DashboardStatistics>(
      '/statistics/dashboard',
      {
        method: 'GET',
      }
    );
    return res.data;
  },
};
