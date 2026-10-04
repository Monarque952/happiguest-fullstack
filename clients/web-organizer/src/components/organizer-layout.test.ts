import { describe, expect, it } from "vitest";
import { getOrganizerLayoutClasses } from "./organizer-layout";

describe("organizer layout classes", () => {
  it("uses the full viewport width for the shell frame and content area", () => {
    const classes = getOrganizerLayoutClasses();

    expect(classes.frame).toContain("w-full");
    expect(classes.frame).not.toContain("max-w-[1440px]");
    expect(classes.content).toContain("w-full");
    expect(classes.content).toContain("min-h-[calc(100vh-4rem)]");
    expect(classes.content).not.toContain("max-w-");
  });
});
