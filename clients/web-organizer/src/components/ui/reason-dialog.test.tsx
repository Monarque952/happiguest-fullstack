// @vitest-environment jsdom
import { fireEvent, render, screen } from "@testing-library/react";
import { describe, expect, it, vi } from "vitest";
import { ReasonDialog } from "./reason-dialog";

describe("ReasonDialog", () => {
  it("requires a non-empty reason before confirming", () => {
    const onConfirm = vi.fn();
    render(<ReasonDialog open title="Motif" description="Indiquez un motif." onCancel={vi.fn()} onConfirm={onConfirm} />);
    fireEvent.click(screen.getByRole("button", { name: "Confirmer" }));
    expect(onConfirm).not.toHaveBeenCalled();
    expect(screen.getByRole("alert").textContent).toContain("obligatoire");
    fireEvent.change(screen.getByRole("textbox"), { target: { value: "Motif valable" } });
    fireEvent.click(screen.getByRole("button", { name: "Confirmer" }));
    expect(onConfirm).toHaveBeenCalledWith("Motif valable");
  });
});
