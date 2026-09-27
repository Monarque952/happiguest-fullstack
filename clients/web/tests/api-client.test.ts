import { afterEach, describe, expect, it, vi } from 'vitest';
import { apiClient } from '@/lib/api/client';
import { ApiError } from '@/lib/api/errors';

describe('client HTTP HappiGuest', () => {
  afterEach(() => {
    vi.restoreAllMocks();
    apiClient.clearSession();
  });

  it('ne tente pas de rafraîchir une session lorsqu’elle est définitivement désactivée', async () => {
    apiClient.setTokens('access-token', 'refresh-token');
    const fetchMock = vi.spyOn(global, 'fetch').mockResolvedValueOnce(
      new Response(
        JSON.stringify({
          error: {
            code: 'ACCOUNT_DISABLED',
            message: 'Compte désactivé',
            requestId: 'request-disabled',
          },
        }),
        { status: 401, headers: { 'Content-Type': 'application/json' } }
      )
    );

    await expect(apiClient.request('/statistics/dashboard')).rejects.toMatchObject<ApiError>({
      code: 'ACCOUNT_DISABLED',
    });
    expect(fetchMock).toHaveBeenCalledTimes(1);
  });

  it('propague le contexte événementiel et un identifiant de requête unique', async () => {
    apiClient.setTokens('access-token', 'refresh-token');
    apiClient.setCurrentEventId('11111111-1111-1111-1111-111111111111');
    let capturedHeaders: Headers | undefined;
    vi.spyOn(global, 'fetch').mockImplementationOnce(async (_url, init) => {
      capturedHeaders = new Headers(init?.headers);
      return new Response(JSON.stringify({ ok: true }), {
        status: 200,
        headers: { 'Content-Type': 'application/json' },
      });
    });

    await apiClient.request('/statistics/dashboard');

    expect(capturedHeaders?.get('X-Event-ID')).toBe(
      '11111111-1111-1111-1111-111111111111'
    );
    expect(capturedHeaders?.get('X-Request-ID')).toMatch(
      /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i
    );
  });
});
