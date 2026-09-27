import { describe, it, expect } from 'vitest';
import { IdempotencyKeyManager, hashPayload } from '@/lib/api/idempotency';

describe('Gestionnaire de Clés d’Idempotence (IdempotencyKeyManager)', () => {
  it('génère une clé d’idempotence valide', () => {
    const manager = new IdempotencyKeyManager();
    const payload = { invitationId: 'inv-1', persons: 2 };
    const key = manager.getKeyForPayload(payload);

    expect(key).toBeDefined();
    expect(typeof key).toBe('string');
    expect(key.length).toBeGreaterThan(10);
  });

  it('conserve rigoureusement la même clé lors d’un retry avec un payload identique', () => {
    const manager = new IdempotencyKeyManager();
    const payload1 = { invitationId: 'inv-1', persons: 2 };
    const key1 = manager.getKeyForPayload(payload1);

    // Exact same intention retry
    const key2 = manager.getKeyForPayload({ invitationId: 'inv-1', persons: 2 });
    expect(key2).toBe(key1);
  });

  it('génère obligatoirement une NOUVELLE clé d’idempotence si le payload change', () => {
    const manager = new IdempotencyKeyManager();
    const payloadOriginal = { invitationId: 'inv-1', persons: 2 };
    const keyOriginal = manager.getKeyForPayload(payloadOriginal);

    // Operator changes persons from 2 to 3
    const payloadModified = { invitationId: 'inv-1', persons: 3 };
    const keyModified = manager.getKeyForPayload(payloadModified);

    expect(keyModified).not.toBe(keyOriginal);
  });

  it('calcule des empreintes distinctes pour des payloads différents', () => {
    const hash1 = hashPayload({ a: 1 });
    const hash2 = hashPayload({ a: 2 });
    const hash3 = hashPayload({ a: 1 });

    expect(hash1).not.toBe(hash2);
    expect(hash1).toBe(hash3);
  });
});
