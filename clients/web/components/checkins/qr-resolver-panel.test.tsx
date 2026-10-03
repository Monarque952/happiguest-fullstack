import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { QrResolverPanel } from './qr-resolver-panel';

const api = vi.hoisted(() => ({
  resolveQr: vi.fn(),
}));

vi.mock('@/lib/api/invitations.service', () => ({
  invitationsService: api,
}));

vi.mock('./qr-camera-scanner', () => ({
  QrCameraScanner: ({
    onDetected,
    onStatusChange,
  }: {
    onDetected: (value: string) => void;
    onStatusChange?: (status: string) => void;
  }) => (
    <div>
      <button type="button" onClick={() => onDetected('I1.MixedCase-QR')}>
        Simuler QR détecté
      </button>
      <button type="button" onClick={() => onStatusChange?.('permission-denied')}>
        Simuler caméra refusée
      </button>
    </div>
  ),
}));

describe('QrResolverPanel', () => {
  beforeEach(() => {
    api.resolveQr.mockReset();
  });

  it('résout un QR détecté par la caméra avec sa valeur exacte', async () => {
    const invitation = { id: 'inv-1', status: 'ACTIVE' };
    const onInvitationResolved = vi.fn();
    api.resolveQr.mockResolvedValue(invitation);

    render(
      <QrResolverPanel
        onInvitationResolved={onInvitationResolved}
        onUnknownQr={vi.fn()}
      />
    );

    fireEvent.click(screen.getByRole('button', { name: /simuler qr détecté/i }));

    await waitFor(() => {
      expect(api.resolveQr).toHaveBeenCalledWith('I1.MixedCase-QR');
    });
    expect(onInvitationResolved).toHaveBeenCalledWith(invitation);
  });

  it('conserve la saisie manuelle comme fallback caméra', () => {
    render(
      <QrResolverPanel
        onInvitationResolved={vi.fn()}
        onUnknownQr={vi.fn()}
      />
    );

    expect(screen.getByLabelText(/valeur du code qr exact/i)).toBeInTheDocument();
    expect(screen.queryByText(/tester qr de référence/i)).not.toBeInTheDocument();
  });

  it('transmet exactement la saisie manuelle sans supprimer ses espaces', async () => {
    const qrValue = '  I1.MixedCase-QR  ';
    api.resolveQr.mockResolvedValue({ id: 'inv-1' });

    render(
      <QrResolverPanel
        onInvitationResolved={vi.fn()}
        onUnknownQr={vi.fn()}
      />
    );

    fireEvent.change(screen.getByLabelText(/valeur du code qr exact/i), {
      target: { value: qrValue },
    });
    fireEvent.submit(screen.getByRole('textbox', { name: /valeur du code qr exact/i }).closest('form')!);

    await waitFor(() => expect(api.resolveQr).toHaveBeenCalledWith(qrValue));
  });

  it('ne lance pas deux résolutions simultanées pour deux détections', async () => {
    let resolveRequest: ((value: unknown) => void) | undefined;
    api.resolveQr.mockImplementation(
      () =>
        new Promise((resolve) => {
          resolveRequest = resolve;
        })
    );

    render(
      <QrResolverPanel
        onInvitationResolved={vi.fn()}
        onUnknownQr={vi.fn()}
      />
    );

    const scannerButton = screen.getByRole('button', { name: /simuler qr détecté/i });
    fireEvent.click(scannerButton);
    fireEvent.click(scannerButton);

    expect(api.resolveQr).toHaveBeenCalledTimes(1);
    resolveRequest?.({ id: 'inv-1' });
    await waitFor(() => expect(api.resolveQr).toHaveBeenCalledTimes(1));
  });
});
