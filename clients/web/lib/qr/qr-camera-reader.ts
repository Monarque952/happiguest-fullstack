import { BrowserQRCodeReader } from '@zxing/browser';

export type QrCameraErrorCode =
  | 'permission-denied'
  | 'not-supported'
  | 'no-camera'
  | 'camera-error';

export interface QrCameraDevice {
  deviceId: string;
  label: string;
}

export interface QrCameraReaderHandle {
  stop: () => void;
  supportsTorch: boolean;
  setTorch: (enabled: boolean) => Promise<boolean>;
}

export interface StartQrCameraOptions {
  video: HTMLVideoElement;
  deviceId?: string;
  onDetected: (value: string) => void;
  onError: (code: QrCameraErrorCode) => void;
}

function createCameraError(code: QrCameraErrorCode): Error & {
  code: QrCameraErrorCode;
} {
  const error = new Error(code) as Error & { code: QrCameraErrorCode };
  error.code = code;
  return error;
}

export function mapQrCameraError(error: unknown): QrCameraErrorCode {
  const message = error instanceof Error ? error.message.toLowerCase() : '';
  if (message.includes('not supported') || message.includes('navigator is not present')) {
    return 'not-supported';
  }

  if (typeof error === 'object' && error !== null && 'name' in error) {
    const name = String((error as { name?: unknown }).name);
    if (name === 'NotAllowedError' || name === 'PermissionDeniedError') {
      return 'permission-denied';
    }
    if (name === 'NotFoundError' || name === 'DevicesNotFoundError') {
      return 'no-camera';
    }
    if (name === 'NotSupportedError' || name === 'TypeError') {
      return 'not-supported';
    }
  }

  if (error instanceof TypeError) {
    return 'not-supported';
  }

  return 'camera-error';
}

export async function listQrCameras(): Promise<QrCameraDevice[]> {
  try {
    const devices = await BrowserQRCodeReader.listVideoInputDevices();
    return devices.map((device, index) => ({
      deviceId: device.deviceId,
      label: device.label || `Caméra ${index + 1}`,
    }));
  } catch (error) {
    throw createCameraError(mapQrCameraError(error));
  }
}

export async function startQrCamera({
  video,
  deviceId,
  onDetected,
  onError,
}: StartQrCameraOptions): Promise<QrCameraReaderHandle> {
  const reader = new BrowserQRCodeReader();
  let stopped = false;
  let controls: {
    stop: () => void;
    switchTorch?: (enabled: boolean) => Promise<void>;
  } | null = null;

  try {
    const scannerControls = await reader.decodeFromVideoDevice(
      deviceId,
      video,
      (result, error, callbackControls) => {
        controls = callbackControls;
        if (stopped || !result) return;

        stopped = true;
        callbackControls.stop();
        onDetected(result.getText());
        void error;
      }
    );
    controls = scannerControls;

    return {
      supportsTorch: Boolean(scannerControls.switchTorch),
      stop: () => {
        if (stopped) return;
        stopped = true;
        controls?.stop();
      },
      setTorch: async (enabled) => {
        if (!controls?.switchTorch) return false;
        await controls.switchTorch(enabled);
        return true;
      },
    };
  } catch (error) {
    const code = mapQrCameraError(error);
    onError(code);
    throw createCameraError(code);
  }
}
