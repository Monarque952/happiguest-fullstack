export const LIVE_REFRESH_INTERVAL_MS = 15_000;

export function shouldRetryQuery(failureCount: number, error: { status?: number } | unknown): boolean {
  const status = typeof error === 'object' && error !== null && 'status' in error
    ? (error as { status?: number }).status
    : undefined;
  if (status === 401 || status === 403 || status === 404 || status === 409) return false;
  return failureCount < 2;
}
