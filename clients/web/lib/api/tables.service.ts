import { apiClient } from '@/lib/api/client';
import { Table, TableRequest } from '@/types/table.types';

export const tablesService = {
  async getTables(): Promise<Table[]> {
    const res = await apiClient.request<Table[]>('/tables', {
      method: 'GET',
    });
    return res.data || [];
  },

  async getTableById(id: string): Promise<Table> {
    const res = await apiClient.request<Table>(`/tables/${id}`, {
      method: 'GET',
    });
    return res.data;
  },

  async createTable(payload: TableRequest): Promise<Table> {
    const res = await apiClient.request<Table>('/tables', {
      method: 'POST',
      body: JSON.stringify(payload),
    });
    return res.data;
  },

  async updateTable(id: string, payload: TableRequest): Promise<void> {
    await apiClient.request(`/tables/${id}`, {
      method: 'PATCH',
      body: JSON.stringify(payload),
    });
  },

  async deleteTable(id: string): Promise<void> {
    await apiClient.request(`/tables/${id}`, {
      method: 'DELETE',
    });
  },
};
