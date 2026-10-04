import { describe, expect, it } from "vitest";
import { getApiBoundaryMessage, getLoginErrorMessage, shouldLogDetailedClientError } from "./ui-state";

describe("API boundary messages", () => {
  it("maps forbidden and missing resources to actionable messages", () => {
    expect(getApiBoundaryMessage("FORBIDDEN")).toContain("autorisé");
    expect(getApiBoundaryMessage("NOT_FOUND")).toContain("introuvable");
  });

  it("explains event lifecycle and permission denials precisely", () => {
    expect(getApiBoundaryMessage("EVENT_NOT_OPERATIONAL")).toContain("archivé");
    expect(getApiBoundaryMessage("EVENT_MEMBERSHIP_EXPIRED")).toContain("expiré");
    expect(getApiBoundaryMessage("EVENT_PERMISSION_DENIED")).toContain("rôle");
  });

  it("uses a safe generic message for unknown failures", () => {
    expect(getApiBoundaryMessage("SOMETHING_ELSE")).toBe("Cette page est momentanément indisponible.");
  });

  it("keeps login failures safe when the response has no usable error payload", () => {
    expect(getLoginErrorMessage({ error: { message: "Identifiants invalides." } })).toBe("Identifiants invalides.");
    expect(getLoginErrorMessage(undefined)).toBe("Impossible de vous connecter.");
  });

  it("does not expose detailed client errors in production", () => {
    expect(shouldLogDetailedClientError("development")).toBe(true);
    expect(shouldLogDetailedClientError("production")).toBe(false);
  });
});
