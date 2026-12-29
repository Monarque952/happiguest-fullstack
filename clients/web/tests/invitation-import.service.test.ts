import { beforeEach, describe, expect, it, vi } from 'vitest';
import { invitationImportService } from '@/lib/api/invitation-import.service';

describe('Invitation import service', () => {
  beforeEach(() => vi.restoreAllMocks());

  it('envoie le CSV au preview sans le placer dans l’URL', async () => {
    let capturedUrl = '';
    let capturedBody = '';
    let capturedContentType = '';
    vi.spyOn(global, 'fetch').mockImplementationOnce(async (url, init) => {
      capturedUrl = String(url);
      capturedBody = String(init?.body);
      capturedContentType = new Headers(init?.headers).get('Content-Type') || '';
      return new Response(JSON.stringify({ schemaVersion: 1, totalRows: 1, validRows: 1, duplicateRows: 0, invalidRows: 0, rows: [] }), {
        status: 200,
        headers: { 'Content-Type': 'application/json' },
      });
    });

    await invitationImportService.preview('event-1', 'display_name,type,capacity\nFamille,SINGLE,2');

    expect(capturedUrl).toContain('/events/event-1/invitations/import/preview');
    expect(capturedUrl).not.toContain('Famille');
    expect(capturedBody).toContain('Famille');
    expect(capturedContentType).toContain('text/csv');
  });

  it('envoie une clé stable au commit et ne retourne pas l’URL UQR', async () => {
    let capturedHeaders: Headers | undefined;
    let capturedBody: Record<string, unknown> | undefined;
    vi.spyOn(global, 'fetch').mockImplementationOnce(async (_url, init) => {
      capturedHeaders = new Headers(init?.headers);
      capturedBody = JSON.parse(String(init?.body)) as Record<string, unknown>;
      return new Response(JSON.stringify({
        batchId: 'batch-1',
        importedCount: 1,
        rows: [{ rowNumber: 2, invitationId: 'inv-1', unifiedQrUrl: 'https://invite.example/i/sensitive-token' }],
      }), { status: 200, headers: { 'Content-Type': 'application/json' } });
    });

    const result = await invitationImportService.commit('event-1', {
      idempotencyKey: 'import-key-1',
      csv: 'display_name,type,capacity\nFamille,SINGLE,2',
    });

    expect(capturedHeaders?.get('Idempotency-Key')).toBe('import-key-1');
    expect(capturedBody).toMatchObject({ idempotencyKey: 'import-key-1' });
    expect(result).toEqual({ batchId: 'batch-1', importedCount: 1 });
    expect(JSON.stringify(result)).not.toContain('sensitive-token');
  });
});
