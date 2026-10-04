import { ApiErrorCode, ApiErrorEnvelope } from '@/types/error.types';

export const ERROR_MESSAGES: Record<string, string> = {
  VALIDATION_ERROR: 'Les données transmises sont invalides ou incomplètes.',
  UNAUTHORIZED: 'Votre session est invalide ou a expiré. Veuillez vous reconnecter.',
  FORBIDDEN: "Vous n'avez pas les autorisations nécessaires pour effectuer cette action.",
  NOT_FOUND: 'La ressource demandée est introuvable.',
  CONFLICT: 'Une incohérence ou un conflit est survenu avec l’état actuel de la ressource.',
  UNKNOWN_INVITATION: 'Aucune invitation ne correspond à ce code QR.',
  ALREADY_USED: 'Cette invitation a déjà été totalement utilisée.',
  CAPACITY_EXCEEDED: 'Le nombre de personnes dépasse la capacité restante autorisée.',
  BLOCKED: 'Cette invitation a été bloquée. Accès refusé.',
  CANCELLED: 'Cette invitation a été annulée de manière définitive.',
  IDEMPOTENCY_CONFLICT: 'Une requête similaire avec des paramètres divergents a déjà été soumise.',
  INVALID_CREDENTIALS: 'Nom d’utilisateur ou mot de passe incorrect.',
  ACCOUNT_DISABLED: 'Ce compte utilisateur a été désactivé. Contactez votre administrateur.',
  RATE_LIMITED: 'Trop de tentatives. Veuillez patienter avant de réessayer.',
  INTERNAL_ERROR: 'Une erreur interne est survenue sur le serveur.',
  DATABASE_UNAVAILABLE: 'Le service de base de données est temporairement indisponible.',
  PASSWORD_CHANGE_REQUIRED: 'Le changement de mot de passe est obligatoire pour continuer.',
  EVENT_CONTEXT_REQUIRED: 'Veuillez sélectionner un événement actif avant de poursuivre.',
  GLOBAL_ROLE_DENIED: 'Votre rôle global ne permet pas cette action.',
  EVENT_NOT_FOUND: 'L’événement demandé est introuvable.',
  EVENT_NOT_OPERATIONAL: 'Cet événement est archivé ou n’est pas opérationnel.',
  EVENT_ACCESS_DENIED: 'Vous n’avez pas d’accès actif à cet événement.',
  EVENT_MEMBERSHIP_EXPIRED: 'Votre accès à cet événement a expiré.',
  EVENT_PERMISSION_DENIED: 'Votre rôle ne permet pas cette action pour cet événement.',
  NETWORK_ERROR: 'Impossible de joindre le serveur. Vérifiez votre connexion réseau.',
};

export class ApiError extends Error {
  public readonly code: ApiErrorCode | string;
  public readonly status: number;
  public readonly requestId?: string;
  public readonly details?: Record<string, string>;

  constructor(
    message: string,
    code: ApiErrorCode | string = 'INTERNAL_ERROR',
    status: number = 500,
    requestId?: string,
    details?: Record<string, string>
  ) {
    super(message);
    this.name = 'ApiError';
    this.code = code;
    this.status = status;
    this.requestId = requestId;
    this.details = details;
  }

  public static fromEnvelope(status: number, envelope?: ApiErrorEnvelope): ApiError {
    const errorData = envelope?.error;
    const code = errorData?.code || 'INTERNAL_ERROR';
    const fallbackMessage = ERROR_MESSAGES[code] || errorData?.message || 'Une erreur inattendue est survenue.';
    const finalMessage = errorData?.message || fallbackMessage;

    return new ApiError(
      finalMessage,
      code,
      status,
      errorData?.requestId,
      errorData?.details
    );
  }

  public static networkError(originalError?: unknown): ApiError {
    return new ApiError(
      ERROR_MESSAGES.NETWORK_ERROR,
      'NETWORK_ERROR',
      0,
      undefined,
      originalError instanceof Error ? { cause: originalError.message } : undefined
    );
  }

  public get userFriendlyMessage(): string {
    return ERROR_MESSAGES[this.code] || this.message;
  }
}
