// @vitest-environment jsdom
import { cleanup, fireEvent, render, screen, waitFor } from "@testing-library/react";
import { afterEach, describe, expect, it, vi } from "vitest";
import { InvitationImportPanel } from "./invitation-import-panel";

const { preview, commit } = vi.hoisted(() => ({ preview: vi.fn(), commit: vi.fn() }));
vi.mock("@/lib/invitation-import", () => ({ organizerInvitationImport: { preview, commit } }));

function chooseCsv(container: HTMLElement) {
  const input = container.querySelector("input[type=file]") as HTMLInputElement;
  fireEvent.change(input, { target: { files: [new File(["display_name,type,capacity\nFamille,SINGLE,2"], "invitations.csv", { type: "text/csv" })] } });
}

describe("InvitationImportPanel", () => {
  afterEach(() => {
    cleanup();
    vi.clearAllMocks();
  });

  it("bloque la confirmation lorsqu’une ligne est invalide", async () => {
    preview.mockResolvedValueOnce({ schemaVersion: 1, totalRows: 1, validRows: 0, duplicateRows: 0, invalidRows: 1, rows: [{ rowNumber: 2, displayName: "", type: "BAD", capacity: null, phone: null, notes: null, tableName: null, guestNames: [], status: "INVALID", issues: ["type invalide"] }] });
    const view = render(<InvitationImportPanel eventId="event-1" />);
    chooseCsv(view.container);
    await screen.findByText("invitations.csv");
    await waitFor(() => expect((screen.getByRole("button", { name: /prévisualiser/i }) as HTMLButtonElement).disabled).toBe(false));
    fireEvent.click(screen.getByRole("button", { name: /prévisualiser/i }));
    expect(await screen.findByText(/Corrigez toutes les lignes/i)).not.toBeNull();
    expect((screen.getByRole("button", { name: /confirmer l’import/i }) as HTMLButtonElement).disabled).toBe(true);
  });

  it("confirme une prévisualisation valide sans afficher le bearer UQR", async () => {
    preview.mockResolvedValueOnce({ schemaVersion: 1, totalRows: 1, validRows: 1, duplicateRows: 0, invalidRows: 0, rows: [{ rowNumber: 2, displayName: "Famille Test", type: "SINGLE", capacity: 2, phone: null, notes: null, tableName: null, guestNames: [], status: "VALID", issues: [] }] });
    commit.mockResolvedValueOnce({ batchId: "batch-1", importedCount: 1 });
    const view = render(<InvitationImportPanel eventId="event-1" />);
    chooseCsv(view.container);
    await screen.findByText("invitations.csv");
    await waitFor(() => expect((screen.getByRole("button", { name: /prévisualiser/i }) as HTMLButtonElement).disabled).toBe(false));
    fireEvent.click(screen.getByRole("button", { name: /prévisualiser/i }));
    const button = await screen.findByRole("button", { name: /confirmer l’import/i });
    await waitFor(() => expect((button as HTMLButtonElement).disabled).toBe(false));
    fireEvent.click(button);
    await waitFor(() => expect(commit).toHaveBeenCalledTimes(1));
    expect(await screen.findByText(/1 invitation\(s\) importée/i)).not.toBeNull();
    expect(screen.queryByText(/invite\.example/i)).toBeNull();
  });
});
