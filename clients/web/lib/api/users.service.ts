import { apiClient } from '@/lib/api/client';
import {
  CreateUserRequest,
  ResetPasswordRequest,
  UpdateUserRequest,
  User,
} from '@/types/auth.types';

export const usersService = {
  async getUser(id: string): Promise<User> {
    const res = await apiClient.request<User>(`/users/${id}`, {
      method: 'GET',
    });
    return res.data;
  },

  async getUsers(): Promise<User[]> {
    const res = await apiClient.request<User[]>('/users', {
      method: 'GET',
    });
    return res.data || [];
  },

  async createUser(payload: CreateUserRequest): Promise<void> {
    await apiClient.request('/users', {
      method: 'POST',
      body: JSON.stringify(payload),
    });
  },

  async updateUser(id: string, payload: UpdateUserRequest): Promise<void> {
    await apiClient.request(`/users/${id}`, {
      method: 'PATCH',
      body: JSON.stringify(payload),
    });
  },

  async disableUser(id: string): Promise<void> {
    await apiClient.request(`/users/${id}/disable`, {
      method: 'POST',
    });
  },

  async enableUser(id: string): Promise<void> {
    await apiClient.request(`/users/${id}/enable`, {
      method: 'POST',
    });
  },

  async resetPassword(id: string, payload: ResetPasswordRequest): Promise<void> {
    await apiClient.request(`/users/${id}/reset-password`, {
      method: 'POST',
      body: JSON.stringify(payload),
    });
  },
};
