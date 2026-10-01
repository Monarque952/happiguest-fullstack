import { describe, expect, it } from 'vitest';
import { LIVE_REFRESH_INTERVAL_MS, shouldRetryQuery } from './query-defaults';

describe('operator query freshness policy', () => {
  it('refreshes active read models every 15 seconds', () => {
    expect(LIVE_REFRESH_INTERVAL_MS).toBe(15_000);
  });

  it('does not retry definitive business or authentication errors', () => {
    expect(shouldRetryQuery(0, { status: 401 })).toBe(false);
    expect(shouldRetryQuery(0, { status: 403 })).toBe(false);
    expect(shouldRetryQuery(0, { status: 404 })).toBe(false);
    expect(shouldRetryQuery(0, { status: 409 })).toBe(false);
    expect(shouldRetryQuery(0, { status: 503 })).toBe(true);
    expect(shouldRetryQuery(2, { status: 503 })).toBe(false);
  });
});
