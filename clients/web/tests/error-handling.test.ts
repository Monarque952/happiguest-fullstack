import { describe, it, expect } from 'vitest';
import { ApiError, ERROR_MESSAGES } from '@/lib/api/errors';

describe('Traitement et Standardisation des Erreurs API', () => {
  it('convertit les enveloppes d’erreur du contrat en messages clairs et compréhensibles', () => {
    const errorCodes = [
      'VALIDATION_ERROR',
      'UNAUTHORIZED',
      'FORBIDDEN',
      'NOT_FOUND',
      'CONFLICT',
      'UNKNOWN_INVITATION',
      'ALREADY_USED',
      'CAPACITY_EXCEEDED',
      'BLOCKED',
      'CANCELLED',
      'IDEMPOTENCY_CONFLICT',
      'INVALID_CREDENTIALS',
      'ACCOUNT_DISABLED',
      'RATE_LIMITED',
      'INTERNAL_ERROR',
      'DATABASE_UNAVAILABLE',
      'PASSWORD_CHANGE_REQUIRED',
      'EVENT_CONTEXT_REQUIRED',
      'GLOBAL_ROLE_DENIED',
      'EVENT_NOT_FOUND',
      'EVENT_NOT_OPERATIONAL',
      'EVENT_ACCESS_DENIED',
      'EVENT_MEMBERSHIP_EXPIRED',
      'EVENT_PERMISSION_DENIED',
      'NETWORK_ERROR',
    ];

    errorCodes.forEach((code) => {
      const envelope = {
        error: {
          code,
          message: `Backend message for ${code}`,
          requestId: 'req-test-uuid',
        },
      };

      const apiError = ApiError.fromEnvelope(400, envelope);
      expect(apiError.code).toBe(code);
      expect(apiError.requestId).toBe('req-test-uuid');
      expect(apiError.userFriendlyMessage).toBe(ERROR_MESSAGES[code]);
      expect(typeof apiError.userFriendlyMessage).toBe('string');
      expect(apiError.userFriendlyMessage.length).toBeGreaterThan(5);
    });
  });

  it('génère une ApiError réseau typée en cas de coupure ou d’indisponibilité', () => {
    const networkErr = ApiError.networkError(new Error('Failed to fetch'));
    expect(networkErr.code).toBe('NETWORK_ERROR');
    expect(networkErr.status).toBe(0);
    expect(networkErr.userFriendlyMessage).toContain('connexion réseau');
  });
});
