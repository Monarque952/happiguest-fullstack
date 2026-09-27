export function generateUUID(): string {
  if (typeof crypto !== 'undefined' && crypto.randomUUID) {
    return crypto.randomUUID();
  }
  return 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, (c) => {
    const r = (Math.random() * 16) | 0;
    const v = c === 'x' ? r : (r & 0x3) | 0x8;
    return v.toString(16);
  });
}

/**
 * Simple hash helper to detect payload changes.
 */
export function hashPayload(payload: unknown): string {
  try {
    const str = JSON.stringify(payload);
    let hash = 0;
    for (let i = 0; i < str.length; i++) {
      const char = str.charCodeAt(i);
      hash = (hash << 5) - hash + char;
      hash |= 0;
    }
    return Math.abs(hash).toString(36);
  } catch {
    return Math.random().toString(36).slice(2);
  }
}

/**
 * Manages idempotency keys: keeps the same key for identical payloads,
 * generates a new key when the payload changes.
 */
export class IdempotencyKeyManager {
  private lastPayloadHash: string | null = null;
  private currentKey: string | null = null;

  public getKeyForPayload(payload: unknown): string {
    const currentHash = hashPayload(payload);
    if (!this.currentKey || this.lastPayloadHash !== currentHash) {
      this.currentKey = generateUUID();
      this.lastPayloadHash = currentHash;
    }
    return this.currentKey;
  }

  public reset(): void {
    this.currentKey = null;
    this.lastPayloadHash = null;
  }

  public get current(): string | null {
    return this.currentKey;
  }
}
