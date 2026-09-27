import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest';
import { authService } from '@/lib/api/auth.service';
import { apiClient } from '@/lib/api/client';
import { ApiError } from '@/lib/api/errors';

describe('Authentification et Gestion de Session', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
    apiClient.clearSession();
  });

  afterEach(() => {
    vi.restoreAllMocks();
  });

  it('gère une connexion réussie et stocke les tokens', async () => {
    const mockAuthResponse = {
      accessToken: 'test-access-token',
      refreshToken: 'test-refresh-token',
      accessTokenExpiresAt: '2026-09-27T12:00:00Z',
      user: {
        id: '11111111-1111-1111-1111-111111111111',
        username: 'admin',
        displayName: 'Administrateur Principal',
        role: 'ADMIN' as const,
        active: true,
        mustChangePassword: false,
      },
    };

    vi.spyOn(global, 'fetch').mockResolvedValueOnce(
      new Response(JSON.stringify(mockAuthResponse), {
        status: 200,
        headers: { 'Content-Type': 'application/json' },
      })
    );

    const result = await authService.login({
      username: 'admin',
      password: 'StrongPassword123!',
    });

    expect(result.accessToken).toBe('test-access-token');
    expect(result.user.role).toBe('ADMIN');
    expect(apiClient.getAccessToken()).toBe('test-access-token');
    expect(apiClient.getRefreshToken()).toBe('test-refresh-token');
  });

  it('gère une erreur de mauvais mot de passe (INVALID_CREDENTIALS / 401)', async () => {
    vi.spyOn(global, 'fetch').mockResolvedValueOnce(
      new Response(
        JSON.stringify({
          error: {
            code: 'INVALID_CREDENTIALS',
            message: 'Nom d’utilisateur ou mot de passe incorrect.',
            requestId: 'req-12345',
          },
        }),
        {
          status: 401,
          headers: { 'Content-Type': 'application/json' },
        }
      )
    );

    await expect(
      authService.login({
        username: 'admin',
        password: 'WrongPassword',
      })
    ).rejects.toThrow(ApiError);

    expect(apiClient.getAccessToken()).toBeNull();
  });

  it('gère la déconnexion et révoque les sessions locales', async () => {
    apiClient.setTokens('existing-at', 'existing-rt');

    vi.spyOn(global, 'fetch').mockResolvedValueOnce(
      new Response(null, { status: 204 })
    );

    await authService.logout();

    expect(apiClient.getAccessToken()).toBeNull();
    expect(apiClient.getRefreshToken()).toBeNull();
  });

  it('restaure et récupère le profil de l’utilisateur connecté', async () => {
    apiClient.setTokens('valid-token', 'valid-refresh');

    const mockUser = {
      id: '22222222-2222-2222-2222-222222222222',
      username: 'supervisor1',
      displayName: 'Superviseur Événement',
      role: 'SUPERVISOR' as const,
      active: true,
      mustChangePassword: false,
    };

    vi.spyOn(global, 'fetch').mockResolvedValueOnce(
      new Response(JSON.stringify(mockUser), {
        status: 200,
        headers: { 'Content-Type': 'application/json' },
      })
    );

    const currentUser = await authService.getCurrentUser();
    expect(currentUser.username).toBe('supervisor1');
    expect(currentUser.role).toBe('SUPERVISOR');
  });
});
