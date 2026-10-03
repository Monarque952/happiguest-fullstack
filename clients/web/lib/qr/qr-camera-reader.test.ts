import { beforeEach, describe, expect, it, vi } from 'vitest';
import {
  listQrCameras,
  mapQrCameraError,
  startQrCamera,
} from './qr-camera-reader';

const zxing = vi.hoisted(() => ({
  listVideoInputDevices: vi.fn(),
  decodeFromVideoDevice: vi.fn(),
}));

vi.mock('@zxing/browser', () => ({
  BrowserQRCodeReader: class MockBrowserQRCodeReader {
    static listVideoInputDevices = zxing.listVideoInputDevices;

    decodeFromVideoDevice = zxing.decodeFromVideoDevice;
  },
}));

describe('qr camera reader', () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  it('normalise les périphériques caméra en conservant leurs identifiants', async () => {
    zxing.listVideoInputDevices.mockResolvedValue([
      { deviceId: 'rear', label: 'Caméra arrière' },
      { deviceId: 'front', label: '' },
    ]);

    await expect(listQrCameras()).resolves.toEqual([
      { deviceId: 'rear', label: 'Caméra arrière' },
      { deviceId: 'front', label: 'Caméra 2' },
    ]);
  });

  it('mappe un refus de permission vers une erreur publique stable', () => {
    expect(mapQrCameraError({ name: 'NotAllowedError' })).toBe(
      'permission-denied'
    );
  });

  it('identifie un navigateur sans énumération des périphériques', () => {
    expect(mapQrCameraError(new Error("Can't enumerate devices, method not supported."))).toBe(
      'not-supported'
    );
  });

  it('émet une seule fois la valeur QR exacte détectée', async () => {
    const onDetected = vi.fn();
    const stop = vi.fn();
    const callback = vi.fn();
    zxing.decodeFromVideoDevice.mockImplementation(
      async (_deviceId, _video, onDecode) => {
        callback.mockImplementation(onDecode);
        return { stop };
      }
    );

    const handle = await startQrCamera({
      video: document.createElement('video'),
      deviceId: 'rear',
      onDetected,
      onError: vi.fn(),
    });

    const qrValue = 'I1.MixedCase-QR-Value';
    callback({ getText: () => qrValue }, undefined, { stop });
    callback({ getText: () => qrValue }, undefined, { stop });

    expect(onDetected).toHaveBeenCalledTimes(1);
    expect(onDetected).toHaveBeenCalledWith(qrValue);
    expect(stop).toHaveBeenCalledTimes(1);
    handle.stop();
  });
});
