import { describe, it, expect, vi, beforeEach } from 'vitest';
import { checkinsService } from '@/lib/api/checkins.service';
import { refusalsService } from '@/lib/api/refusals.service';
import { apiClient } from '@/lib/api/client';

describe('Passages, Contrôle d’Accès & Reverse Check-in', () => {
  beforeEach(() => {
    vi.restoreAllMocks();
    apiClient.setTokens('mock-token', 'mock-refresh');
  });

  it('exécute un check-in avec l’en-tête Idempotency-Key', async () => {
    let capturedHeaders: Headers | undefined;
    let capturedBody: any;

    vi.spyOn(global, 'fetch').mockImplementationOnce(async (url, init) => {
      capturedHeaders = new Headers(init?.headers);
      capturedBody = JSON.parse(init?.body as string);
      return new Response(
        JSON.stringify({
          checkInId: 'ck-12345',
          invitationId: 'inv-1',
          persons: 2,
          admittedCount: 2,
          remainingCount: 0,
          invitationStatus: 'USED',
          createdAt: '2026-09-27T10:00:00Z',
        }),
        {
          status: 200,
          headers: { 'Content-Type': 'application/json' },
        }
      );
    });

    const response = await checkinsService.recordCheckIn(
      { invitationId: 'inv-1', persons: 2 },
      'idem-uuid-test-key-1'
    );

    expect(response.checkInId).toBe('ck-12345');
    expect(capturedHeaders?.get('Idempotency-Key')).toBe('idem-uuid-test-key-1');
    expect(capturedBody.persons).toBe(2);
  });

  it('exécute un reverse check-in avec un motif obligatoire', async () => {
    let capturedBody: any;

    vi.spyOn(global, 'fetch').mockImplementationOnce(async (url, init) => {
      capturedBody = JSON.parse(init?.body as string);
      return new Response(null, { status: 200 });
    });

    await checkinsService.reverseCheckIn('ck-12345', 'Erreur de saisie opérateur');
    expect(capturedBody.reason).toBe('Erreur de saisie opérateur');
  });

  it('enregistre un refus d’accès officiel avec motif et clé idempotente', async () => {
    let capturedHeaders: Headers | undefined;
    let capturedBody: any;

    vi.spyOn(global, 'fetch').mockImplementationOnce(async (url, init) => {
      capturedHeaders = new Headers(init?.headers);
      capturedBody = JSON.parse(init?.body as string);
      return new Response(
        JSON.stringify({
          refusalId: 'ref-999',
          createdAt: '2026-09-27T10:05:00Z',
        }),
        {
          status: 200,
          headers: { 'Content-Type': 'application/json' },
        }
      );
    });

    const res = await refusalsService.recordRefusal(
      {
        invitationId: 'inv-1',
        reason: 'Invitation bloquée',
      },
      'idem-uuid-refusal-1'
    );

    expect(res.refusalId).toBe('ref-999');
    expect(capturedHeaders?.get('Idempotency-Key')).toBe('idem-uuid-refusal-1');
    expect(capturedBody.reason).toBe('Invitation bloquée');
  });
});
