import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { QrCameraScanner } from './qr-camera-scanner';

const qr = vi.hoisted(() => ({
  listQrCameras: vi.fn(),
  startQrCamera: vi.fn(),
}));

vi.mock('@/lib/qr/qr-camera-reader', () => qr);

describe('QrCameraScanner', () => {
  beforeEach(() => {
    qr.listQrCameras.mockReset();
    qr.startQrCamera.mockReset();
    qr.listQrCameras.mockResolvedValue([
      { deviceId: 'rear', label: 'Caméra arrière' },
      { deviceId: 'front', label: 'Caméra avant' },
    ]);
    qr.startQrCamera.mockResolvedValue({
      stop: vi.fn(),
      setTorch: vi.fn().mockResolvedValue(true),
    });
  });

  it('démarre la caméra et affiche le choix lorsqu’il y a plusieurs périphériques', async () => {
    render(<QrCameraScanner onDetected={vi.fn()} />);

    fireEvent.click(screen.getByRole('button', { name: /activer la caméra/i }));

    expect(await screen.findByLabelText('Caméra utilisée')).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /arrêter la caméra/i })).toBeInTheDocument();
    expect(qr.startQrCamera).toHaveBeenCalledWith(
      expect.objectContaining({ deviceId: 'rear', video: expect.any(HTMLVideoElement) })
    );
  });

  it('émet une seule détection et arrête le scanner', async () => {
    const onDetected = vi.fn();
    const stop = vi.fn();
    let options: { onDetected: (value: string) => void } | undefined;
    qr.startQrCamera.mockImplementation(async (nextOptions) => {
      options = nextOptions;
      return { stop, setTorch: vi.fn().mockResolvedValue(false) };
    });

    render(<QrCameraScanner onDetected={onDetected} />);
    fireEvent.click(screen.getByRole('button', { name: /activer la caméra/i }));
    await waitFor(() => expect(options).toBeDefined());

    options?.onDetected('I1.MixedCase-QR');
    options?.onDetected('I1.MixedCase-QR');

    expect(onDetected).toHaveBeenCalledTimes(1);
    expect(onDetected).toHaveBeenCalledWith('I1.MixedCase-QR');
    expect(stop).toHaveBeenCalledTimes(1);
  });

  it('annonce une permission refusée et conserve un démarrage manuel possible', async () => {
    qr.startQrCamera.mockRejectedValue({ code: 'permission-denied' });

    render(<QrCameraScanner onDetected={vi.fn()} />);
    fireEvent.click(screen.getByRole('button', { name: /activer la caméra/i }));

    expect(await screen.findByRole('alert')).toHaveTextContent(/autorisation de la caméra/i);
    expect(screen.getByRole('button', { name: /activer la caméra/i })).toBeInTheDocument();
  });

  it('arrête le flux lorsque le composant est démonté', async () => {
    const stop = vi.fn();
    qr.startQrCamera.mockResolvedValue({ stop, setTorch: vi.fn().mockResolvedValue(false) });
    const view = render(<QrCameraScanner onDetected={vi.fn()} />);

    fireEvent.click(screen.getByRole('button', { name: /activer la caméra/i }));
    await waitFor(() => expect(qr.startQrCamera).toHaveBeenCalled());
    view.unmount();

    expect(stop).toHaveBeenCalledTimes(1);
  });

  it('expose un statut vocal et un contrôle de lampe accessible', async () => {
    qr.startQrCamera.mockResolvedValue({
      stop: vi.fn(),
      supportsTorch: true,
      setTorch: vi.fn().mockResolvedValue(true),
    });
    render(<QrCameraScanner onDetected={vi.fn()} />);

    expect(screen.getByRole('status')).toHaveAttribute('aria-live', 'polite');
    fireEvent.click(screen.getByRole('button', { name: /activer la caméra/i }));

    expect(await screen.findByRole('button', { name: /allumer la lampe/i })).toBeInTheDocument();
    expect(screen.getByLabelText(/aperçu de la caméra/i)).toBeInTheDocument();
  });

  it('désactive l’action caméra lorsque le panneau est indisponible', () => {
    render(<QrCameraScanner disabled onDetected={vi.fn()} />);

    expect(screen.getByRole('button', { name: /activer la caméra/i })).toBeDisabled();
  });
});
