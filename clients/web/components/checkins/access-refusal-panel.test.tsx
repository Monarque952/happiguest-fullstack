import { fireEvent, render, screen } from '@testing-library/react';
import { describe, expect, it, vi } from 'vitest';
import { AccessRefusalPanel } from './access-refusal-panel';

vi.mock('@/lib/api/refusals.service', () => ({
  refusalsService: { recordRefusal: vi.fn() },
}));

describe('AccessRefusalPanel', () => {
  it('ne révèle pas la valeur du QR inconnu dans le formulaire de refus', () => {
    const unknownQr = 'I1.SecretQrValueThatMustStayOpaque';

    render(
      <AccessRefusalPanel
        unknownQr={unknownQr}
        onSuccess={vi.fn()}
        onCancel={vi.fn()}
      />
    );

    expect(screen.getByText(/code qr non reconnu/i)).toBeInTheDocument();
    expect(screen.queryByText(/SecretQrValueThatMustStayOpaque/i)).not.toBeInTheDocument();
    expect(screen.queryByText(/I1\.SecretQr/i)).not.toBeInTheDocument();
  });
});
