export function getApiBoundaryMessage(code: string): string {
  if (code === "FORBIDDEN") return "Vous n’êtes pas autorisé à consulter cette page.";
  if (code === "NOT_FOUND") return "La ressource demandée est introuvable.";
  return "Cette page est momentanément indisponible.";
}
