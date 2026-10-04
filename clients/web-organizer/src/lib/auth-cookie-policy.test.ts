import { describe, expect, it } from "vitest";
import { refreshCookieMaxAge } from "./runtime";

describe("politique de session Organizer", () => {
  it("conserve le cookie de renouvellement pendant la durée backend de 30 jours", () => {
    expect(refreshCookieMaxAge).toBe(60 * 60 * 24 * 30);
  });
});
