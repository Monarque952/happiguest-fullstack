import { describe, it, expect, vi, beforeEach } from 'vitest';
import { invitationsService } from '@/lib/api/invitations.service';
import { apiClient } from '@/lib/api/client';

describe('Invitations & Contrat QR', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
    apiClient.setTokens('mock-token', 'mock-refresh');
  });

  it('crée une invitation avec le code QR préexistant', async () => {
    const payload = {
      qrValue: 'I1.yCOwiaPXkVxmnoUpqAK-V9kN48_U5IsAoKoyGO0l3Q4',
      displayName: 'Famille VIP Mukendi',
      type: 'COUPLE' as const,
      capacity: 2,
      tableId: '33333333-3333-3333-3333-333333333333',
      phone: '+243999000111',
      notes: 'Protocole',
      guests: [{ name: 'Albert Mukendi' }, { name: 'Thérèse Mukendi' }],
    };

    let capturedBody: any;
    vi.spyOn(global, 'fetch').mockImplementationOnce(async (url, init) => {
      capturedBody = JSON.parse(init?.body as string);
      return new Response(
        JSON.stringify({
          id: '44444444-4444-4444-4444-444444444444',
          ...payload,
          admittedCount: 0,
          remainingCount: 2,
          status: 'ACTIVE',
        }),
        {
          status: 200,
          headers: { 'Content-Type': 'application/json' },
        }
      );
    });

    const result = await invitationsService.createInvitation(payload);
    expect(result.id).toBeDefined();
    expect(capturedBody.qrValue).toBe(
      'I1.yCOwiaPXkVxmnoUpqAK-V9kN48_U5IsAoKoyGO0l3Q4'
    );
  });

  it('modifie une invitation SANS inclure la propriété qrValue (immuable)', async () => {
    const updatePayload = {
      displayName: 'Famille VIP Mukendi Mis à jour',
      type: 'COUPLE' as const,
      capacity: 4, // Capacité modifiée librement (pas hardcodée à 2)
      notes: 'Table avancée',
      guests: [
        { id: 'guest-1', name: 'Albert Mukendi' },
        { name: 'Nouvel Invité sans ID' },
      ],
    };

    let capturedBody: any;
    let capturedMethod: string | undefined;

    vi.spyOn(global, 'fetch').mockImplementationOnce(async (url, init) => {
      capturedMethod = init?.method;
      capturedBody = JSON.parse(init?.body as string);
      return new Response(
        JSON.stringify({
          id: '44444444-4444-4444-4444-444444444444',
          qrValue: null,
          ...updatePayload,
          admittedCount: 0,
          remainingCount: 4,
          status: 'ACTIVE',
        }),
        {
          status: 200,
          headers: { 'Content-Type': 'application/json' },
        }
      );
    });

    await invitationsService.updateInvitation('44444444-4444-4444-4444-444444444444', updatePayload);

    expect(capturedMethod).toBe('PATCH');
    // Critical constraint: qrValue must be strictly absent from update schema!
    expect(capturedBody).not.toHaveProperty('qrValue');
    expect(capturedBody.capacity).toBe(4);
    // Verifies guest with existing ID is preserved
    expect(capturedBody.guests[0].id).toBe('guest-1');
  });

  it('gère la recherche et la pagination supérieure à 100 éléments', async () => {
    let capturedUrl: string = '';

    // Mock page 0 with 100 items and X-Has-Next: true
    vi.spyOn(global, 'fetch').mockImplementationOnce(async (url) => {
      capturedUrl = url.toString();
      const mockItems = Array.from({ length: 100 }, (_, i) => ({
        id: `inv-${i}`,
        displayName: `Invité ${i}`,
        type: 'SINGLE',
        capacity: 1,
        admittedCount: 0,
        remainingCount: 1,
        status: 'ACTIVE',
        guests: [],
      }));

      const headers = new Headers();
      headers.set('Content-Type', 'application/json');
      headers.set('X-Page', '0');
      headers.set('X-Page-Size', '100');
      headers.set('X-Has-Next', 'true');

      return new Response(JSON.stringify(mockItems), {
        status: 200,
        headers,
      });
    });

    const page0 = await invitationsService.getInvitations({
      query: 'Mukendi',
      page: 0,
      size: 100,
    });

    expect(capturedUrl).toContain('query=Mukendi');
    expect(capturedUrl).toContain('page=0');
    expect(capturedUrl).toContain('size=100');
    expect(page0.data.length).toBe(100);
    expect(page0.pagination.hasNext).toBe(true);
    expect(page0.pagination.page).toBe(0);

    // Mock page 1 with remaining 30 items and X-Has-Next: false (total 130 > 100)
    vi.spyOn(global, 'fetch').mockImplementationOnce(async () => {
      const mockItemsPage1 = Array.from({ length: 30 }, (_, i) => ({
        id: `inv-${100 + i}`,
        displayName: `Invité ${100 + i}`,
        type: 'SINGLE',
        capacity: 1,
        admittedCount: 0,
        remainingCount: 1,
        status: 'ACTIVE',
        guests: [],
      }));

      const headers = new Headers();
      headers.set('Content-Type', 'application/json');
      headers.set('X-Page', '1');
      headers.set('X-Page-Size', '100');
      headers.set('X-Has-Next', 'false');

      return new Response(JSON.stringify(mockItemsPage1), {
        status: 200,
        headers,
      });
    });

    const page1 = await invitationsService.getInvitations({
      query: 'Mukendi',
      page: 1,
      size: 100,
    });

    expect(page1.data.length).toBe(30);
    expect(page1.pagination.hasNext).toBe(false);
    expect(page1.pagination.page).toBe(1);
  });

  it('résout le QR exact par POST sans jamais le placer dans une URL', async () => {
    let capturedUrl: string = '';
    let capturedBody: any;

    vi.spyOn(global, 'fetch').mockImplementationOnce(async (url, init) => {
      capturedUrl = url.toString();
      capturedBody = JSON.parse(init?.body as string);
      return new Response(
        JSON.stringify({
          id: 'test-invitation-id',
          displayName: 'Test Résolution',
          type: 'SINGLE',
          capacity: 1,
          admittedCount: 0,
          remainingCount: 1,
          status: 'ACTIVE',
          guests: [],
        }),
        {
          status: 200,
          headers: { 'Content-Type': 'application/json' },
        }
      );
    });

    const qr = 'I1.yCOwiaPXkVxmnoUpqAK-V9kN48_U5IsAoKoyGO0l3Q4';
    await invitationsService.resolveQr(qr);

    // CRITICAL: The QR must NEVER be in the URL path or search query!
    expect(capturedUrl).not.toContain(qr);
    expect(capturedUrl).toContain('/invitations/resolve');
    // Must be in JSON body exactly as-is
    expect(capturedBody.qrValue).toBe(qr);
  });

  it('exécute les actions de blocage, déblocage et annulation avec motif', async () => {
    let capturedBody: any;
    vi.spyOn(global, 'fetch').mockImplementationOnce(async (url, init) => {
      capturedBody = JSON.parse(init?.body as string);
      return new Response(JSON.stringify({ id: 'inv-1', status: 'BLOCKED' }), {
        status: 200,
        headers: { 'Content-Type': 'application/json' },
      });
    });

    await invitationsService.blockInvitation('inv-1', 'Badge perdu');
    expect(capturedBody.reason).toBe('Badge perdu');

    vi.spyOn(global, 'fetch').mockImplementationOnce(async (url, init) => {
      capturedBody = JSON.parse(init?.body as string);
      return new Response(JSON.stringify({ id: 'inv-1', status: 'ACTIVE' }), {
        status: 200,
        headers: { 'Content-Type': 'application/json' },
      });
    });

    await invitationsService.unblockInvitation('inv-1', 'Badge retrouvé');
    expect(capturedBody.reason).toBe('Badge retrouvé');

    vi.spyOn(global, 'fetch').mockImplementationOnce(async (url, init) => {
      capturedBody = JSON.parse(init?.body as string);
      return new Response(null, { status: 200 });
    });

    await invitationsService.cancelInvitation('inv-1', 'Annulation hôte');
    expect(capturedBody.reason).toBe('Annulation hôte');
  });
});
