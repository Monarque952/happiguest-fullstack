import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { InvitationImportPanel } from './invitation-import-panel';

const importService = vi.hoisted(() => ({
  preview: vi.fn(),
  commit: vi.fn(),
}));

vi.mock('@/lib/api/invitation-import.service', () => ({ invitationImportService: importService }));

function selectCsv(container: HTMLElement, content = 'display_name,type,capacity\nFamille,SINGLE,2') {
  const input = container.querySelector('input[type="file"]') as HTMLInputElement;
  fireEvent.change(input, { target: { files: [new File([content], 'invitations.csv', { type: 'text/csv' })] } });
}

describe('InvitationImportPanel', () => {
  beforeEach(() => {
    importService.preview.mockReset();
    importService.commit.mockReset();
  });

  it('bloque la confirmation lorsqu’une ligne est invalide', async () => {
    importService.preview.mockResolvedValue({
      schemaVersion: 1,
      totalRows: 1,
      validRows: 0,
      duplicateRows: 0,
      invalidRows: 1,
      rows: [{ rowNumber: 2, displayName: '', type: 'BAD', capacity: null, phone: null, notes: null, tableName: null, guestNames: [], status: 'INVALID', issues: ['type invalide'] }],
    });
    const view = render(<InvitationImportPanel eventId="event-1" />);
    selectCsv(view.container);
    await screen.findByText('invitations.csv');
    const preview = await screen.findByRole('button', { name: /prévisualiser/i });
    await waitFor(() => expect(preview).toBeEnabled());
    fireEvent.click(preview);

    expect(await screen.findByText(/Corrigez toutes les lignes/i)).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /confirmer l’import/i })).toBeDisabled();
    expect(importService.commit).not.toHaveBeenCalled();
  });

  it('committe une prévisualisation valide et n’affiche pas le bearer retourné', async () => {
    importService.preview.mockResolvedValue({
      schemaVersion: 1,
      totalRows: 1,
      validRows: 1,
      duplicateRows: 0,
      invalidRows: 0,
      rows: [{ rowNumber: 2, displayName: 'Famille Test', type: 'SINGLE', capacity: 2, phone: null, notes: null, tableName: null, guestNames: [], status: 'VALID', issues: [] }],
    });
    importService.commit.mockResolvedValue({ batchId: 'batch-1', importedCount: 1 });
    const view = render(<InvitationImportPanel eventId="event-1" />);
    selectCsv(view.container);
    await screen.findByText('invitations.csv');
    const preview = await screen.findByRole('button', { name: /prévisualiser/i });
    await waitFor(() => expect(preview).toBeEnabled());
    fireEvent.click(preview);
    const commit = await screen.findByRole('button', { name: /confirmer l’import/i });
    expect(commit).toBeEnabled();
    fireEvent.click(commit);

    await waitFor(() => expect(importService.commit).toHaveBeenCalledTimes(1));
    expect(await screen.findByText(/1 invitation\(s\) importée/i)).toBeInTheDocument();
    expect(screen.queryByText(/invite\.example/i)).not.toBeInTheDocument();
  });
});
