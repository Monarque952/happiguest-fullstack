import { describe, expect, it, vi } from "vitest";
import { organizerInvitationImport } from "./invitation-import";

const { apiFetch } = vi.hoisted(() => ({ apiFetch: vi.fn() }));
vi.mock("./api", () => ({ apiFetch }));

describe("organizer invitation import", () => {
  it("sends the CSV to preview with event context", async () => {
    apiFetch.mockResolvedValueOnce({ schemaVersion: 1, totalRows: 1, validRows: 1, duplicateRows: 0, invalidRows: 0, rows: [] });
    await organizerInvitationImport.preview("event-1", "display_name,type,capacity\nFamille,SINGLE,2");
    expect(apiFetch).toHaveBeenCalledWith(
      "/api/v1/events/event-1/invitations/import/preview",
      expect.objectContaining({ method: "POST", body: expect.stringContaining("Famille") }),
      { eventId: "event-1" },
    );
  });

  it("does not expose the UQR returned by the commit response", async () => {
    apiFetch.mockResolvedValueOnce({ batchId: "batch-1", importedCount: 1, rows: [{ rowNumber: 2, unifiedQrUrl: "https://invite.example/i/secret" }] });
    const result = await organizerInvitationImport.commit("event-1", "csv", "key-1");
    expect(result).toEqual({ batchId: "batch-1", importedCount: 1 });
    expect(result).not.toHaveProperty("unifiedQrUrl");
  });
});
