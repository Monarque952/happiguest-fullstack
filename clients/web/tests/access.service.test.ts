import { beforeEach, describe, expect, it, vi } from 'vitest';
import { accessService } from '@/lib/api/access.service';

describe('Access service', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
  });

  it('résout le QR avec le contrat POST événement sans placer le contenu dans l’URL', async () => {
    let capturedUrl = '';
    let capturedBody: Record<string, unknown> | undefined;

    vi.spyOn(global, 'fetch').mockImplementationOnce(async (url, init) => {
      capturedUrl = String(url);
      capturedBody = JSON.parse(init?.body as string) as Record<string, unknown>;
      return new Response(JSON.stringify({ decision: 'ADMIT', displayName: 'Famille Kabeya' }), {
        status: 200,
        headers: { 'Content-Type': 'application/json' },
      });
    });

    const decision = await accessService.resolveQr('event-1', {
      qrContent: 'https://invite.example/opaque-secret',
      gateId: 'gate-1',
    });

    expect(decision.decision).toBe('ADMIT');
    expect(capturedUrl).toContain('/events/event-1/access/resolve-qr');
    expect(capturedUrl).not.toContain('opaque-secret');
    expect(capturedBody).toEqual({
      qrContent: 'https://invite.example/opaque-secret',
      gateId: 'gate-1',
    });
  });

  it('envoie la clé stable d’idempotence pour un check-in', async () => {
    let capturedHeaders: Headers | undefined;
    let capturedBody: Record<string, unknown> | undefined;

    vi.spyOn(global, 'fetch').mockImplementationOnce(async (_url, init) => {
      capturedHeaders = new Headers(init?.headers);
      capturedBody = JSON.parse(init?.body as string) as Record<string, unknown>;
      return new Response(JSON.stringify({
        checkInId: 'check-in-1',
        invitationId: 'inv-1',
        persons: 2,
        admittedCount: 2,
        remainingCount: 3,
        invitationStatus: 'PARTIALLY_USED',
        createdAt: '2026-12-29T10:00:00Z',
      }), {
        status: 200,
        headers: { 'Content-Type': 'application/json' },
      });
    });

    await accessService.checkIn('event-1', {
      qrContent: 'opaque-secret',
      persons: 2,
      gateId: 'gate-1',
      clientRequestId: 'idem-1',
    }, 'idem-1');

    expect(capturedHeaders?.get('Idempotency-Key')).toBe('idem-1');
    expect(capturedBody).toMatchObject({
      qrContent: 'opaque-secret',
      persons: 2,
      gateId: 'gate-1',
      clientRequestId: 'idem-1',
    });
  });
});
