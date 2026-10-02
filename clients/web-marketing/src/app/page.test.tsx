import { cleanup, render, screen } from "@testing-library/react";
import "@testing-library/jest-dom/vitest";
import { afterEach, describe, expect, it } from "vitest";
import HomePage from "./page";

afterEach(() => cleanup());

describe("public marketing page", () => {
  it("explains the product and exposes the three portal destinations", () => {
    render(<HomePage />);

    expect(screen.getByRole("heading", { name: /Un événement qui se vit pleinement/i })).toBeTruthy();
    expect(screen.getByRole("link", { name: /Préparer un événement/i }).getAttribute("href")).toBe("https://guest.happinesskolwezi.com/organizer");
    expect(screen.getByRole("link", { name: /J'ai une invitation/i }).getAttribute("href")).toBe("https://invite.happinesskolwezi.com");
    expect(screen.getByRole("link", { name: /Portail opérationnel/i }).getAttribute("href")).toBe("https://guest.happinesskolwezi.com");
  });

  it("keeps navigation landmarks and the mobile menu control accessible", () => {
    render(<HomePage />);

    expect(screen.getByRole("banner")).toBeTruthy();
    expect(screen.getByRole("navigation", { name: "Navigation principale" })).toBeTruthy();
    expect(screen.getByRole("button", { name: "Menu" })).toHaveAttribute("aria-expanded", "false");
  });
});
