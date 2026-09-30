import { describe, expect, it } from "vitest";
import { getApiBoundaryMessage } from "./ui-state";

describe("API boundary messages", () => {
  it("maps forbidden and missing resources to actionable messages", () => {
    expect(getApiBoundaryMessage("FORBIDDEN")).toContain("autorisé");
    expect(getApiBoundaryMessage("NOT_FOUND")).toContain("introuvable");
  });

  it("uses a safe generic message for unknown failures", () => {
    expect(getApiBoundaryMessage("SOMETHING_ELSE")).toBe("Cette page est momentanément indisponible.");
  });
});
