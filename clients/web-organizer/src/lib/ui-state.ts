export function getApiBoundaryMessage(code: string): string {
  if (code === "FORBIDDEN") return "Vous n’êtes pas autorisé à consulter cette page.";
  if (code === "GLOBAL_ROLE_DENIED") return "Votre rôle global ne permet pas cette action.";
  if (code === "EVENT_NOT_FOUND") return "L’événement demandé est introuvable.";
  if (code === "EVENT_NOT_OPERATIONAL") return "Cet événement est archivé ou n’est pas opérationnel.";
  if (code === "EVENT_ACCESS_DENIED") return "Vous n’avez pas d’accès actif à cet événement.";
  if (code === "EVENT_MEMBERSHIP_EXPIRED") return "Votre accès à cet événement a expiré.";
  if (code === "EVENT_PERMISSION_DENIED") return "Votre rôle ne permet pas cette action pour cet événement.";
  if (code === "NOT_FOUND") return "La ressource demandée est introuvable.";
  return "Cette page est momentanément indisponible.";
}

export function getLoginErrorMessage(payload: unknown): string {
  if (typeof payload === "object" && payload !== null && "error" in payload) {
    const error = (payload as { error?: { message?: unknown } }).error;
    if (typeof error?.message === "string" && error.message.trim()) return error.message;
  }
  return "Impossible de vous connecter.";
}

export function shouldLogDetailedClientError(environment: string | undefined): boolean {
  return environment !== "production";
}
