export function getApiBoundaryMessage(code: string): string {
  if (code === "FORBIDDEN") return "Vous n’êtes pas autorisé à consulter cette page.";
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
