import { beforeEach, describe, expect, it, vi } from 'vitest';
import { apiClient } from '@/lib/api/client';
import { eventsService } from '@/lib/api/events.service';
import { usersService } from '@/lib/api/users.service';

vi.mock('@/lib/api/client', () => ({
  apiClient: {
    request: vi.fn(),
  },
}));

describe('services du cycle de vie V1.1', () => {
  const response = (data: unknown) => ({
    data,
    headers: new Headers(),
    status: 200,
  });

  beforeEach(() => {
    vi.mocked(apiClient.request).mockReset();
  });

  it('met à jour et restaure un membership via les routes dédiées', async () => {
    vi.mocked(apiClient.request)
      .mockResolvedValueOnce(response({ id: 'm-1' }))
      .mockResolvedValueOnce(response({ id: 'm-1', status: 'ACTIVE' }));

    await eventsService.updateEventMembership('e-1', 'm-1', {
      role: 'SUPERVISOR',
      expiresAt: null,
    });
    await eventsService.restoreEventMembership('e-1', 'm-1');

    expect(apiClient.request).toHaveBeenNthCalledWith(
      1,
      '/events/e-1/memberships/m-1',
      expect.objectContaining({ method: 'PATCH' })
    );
    expect(apiClient.request).toHaveBeenNthCalledWith(
      2,
      '/events/e-1/memberships/m-1/restore',
      { method: 'POST' }
    );
  });

  it('expose les routes d’archivage et de restauration d’organisation', async () => {
    vi.mocked(apiClient.request)
      .mockResolvedValueOnce(response({ id: 'org-1', status: 'ARCHIVED' }))
      .mockResolvedValueOnce(response({ id: 'org-1', status: 'ACTIVE' }));

    await eventsService.archiveOrganization('org-1');
    await eventsService.restoreOrganization('org-1');

    expect(apiClient.request).toHaveBeenNthCalledWith(1, '/organizations/org-1/archive', {
      method: 'POST',
    });
    expect(apiClient.request).toHaveBeenNthCalledWith(2, '/organizations/org-1/restore', {
      method: 'POST',
    });
  });

  it('récupère le détail d’un utilisateur', async () => {
    vi.mocked(apiClient.request).mockResolvedValueOnce(response({
      id: 'u-1', username: 'agent', displayName: 'Agent', role: 'AGENT', active: true,
    }));

    await usersService.getUser('u-1');

    expect(apiClient.request).toHaveBeenCalledWith('/users/u-1', { method: 'GET' });
  });
});
