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
    apiClient.setTokens(res.data.accessToken, res.data.refreshToken);
    return res.data;
  },

  async logout(): Promise<void> {
    const refreshToken = apiClient.getRefreshToken();
    if (refreshToken) {
      try {
        await apiClient.request('/auth/logout', {
          method: 'POST',
          body: JSON.stringify({ refreshToken }),
          skipEventContext: true,
        });
      } catch {
        // Safe ignore on logout network fail
      }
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
