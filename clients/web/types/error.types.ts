export type ApiErrorCode =
  | 'VALIDATION_ERROR'
  | 'UNAUTHORIZED'
  | 'FORBIDDEN'
  | 'NOT_FOUND'
  | 'CONFLICT'
  | 'UNKNOWN_INVITATION'
  | 'ALREADY_USED'
  | 'CAPACITY_EXCEEDED'
  | 'BLOCKED'
  | 'CANCELLED'
  | 'IDEMPOTENCY_CONFLICT'
  | 'INVALID_CREDENTIALS'
  | 'ACCOUNT_DISABLED'
  | 'RATE_LIMITED'
  | 'INTERNAL_ERROR'
  | 'DATABASE_UNAVAILABLE'
  | 'PASSWORD_CHANGE_REQUIRED'
  | 'EVENT_CONTEXT_REQUIRED'
  | 'NETWORK_ERROR';

export interface ApiErrorEnvelope {
  error: {
    code: ApiErrorCode | string;
    message: string;
    requestId: string;
    details?: Record<string, string>;
  };
}
