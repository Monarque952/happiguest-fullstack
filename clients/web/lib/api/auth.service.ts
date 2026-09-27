import { apiClient } from '@/lib/api/client';
import {
  AuthResponse,
  ChangePasswordRequest,
  LoginRequest,
  PublicUser,
} from '@/types/auth.types';
import { EventMembership } from '@/types/event.types';

export const authService = {
  async login(request: LoginRequest): Promise<AuthResponse> {
    const res = await apiClient.request<AuthResponse>('/auth/login', {
      method: 'POST',
      body: JSON.stringify(request),
      skipAuth: true,
      skipEventContext: true,
    });
    return res.data;
  },

  async logout(): Promise<void> {
    try {
      await apiClient.request('/auth/logout', {
        method: 'POST',
        skipEventContext: true,
      });
    } catch {
      // Safe ignore on logout network fail; the proxy still clears its cookies.
    }
    apiClient.clearSession();
  },

  async getCurrentUser(): Promise<PublicUser> {
    const res = await apiClient.request<PublicUser>('/auth/me', {
      method: 'GET',
      skipEventContext: true,
    });
    return res.data;
  },

  async changePassword(request: ChangePasswordRequest): Promise<PublicUser> {
    const res = await apiClient.request<PublicUser>('/auth/change-password', {
      method: 'POST',
      body: JSON.stringify(request),
      skipEventContext: true,
    });
    return res.data;
  },

  async getMyEvents(): Promise<EventMembership[]> {
    const res = await apiClient.request<EventMembership[]>('/me/events', {
      method: 'GET',
      skipEventContext: true,
    });
    return res.data;
  },
};
