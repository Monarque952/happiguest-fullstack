'use client';

import React, { useCallback, useEffect, useRef, useState } from 'react';
import { Camera, CameraOff, Flashlight, Loader2, RefreshCw } from 'lucide-react';
import {
  listQrCameras,
  QrCameraDevice,
  QrCameraErrorCode,
  QrCameraReaderHandle,
  startQrCamera,
} from '@/lib/qr/qr-camera-reader';

export type QrCameraStatus =
  | 'idle'
  | 'starting'
  | 'scanning'
  | 'detected'
  | QrCameraErrorCode;

export interface QrCameraScannerProps {
  disabled?: boolean;
  onDetected: (value: string) => void;
  onStatusChange?: (status: QrCameraStatus) => void;
}

const STATUS_COPY: Partial<Record<QrCameraStatus, string>> = {
  'permission-denied':
    "L'autorisation de la caméra a été refusée. Utilisez la saisie manuelle ci-dessous ou autorisez la caméra dans les réglages du navigateur.",
  'not-supported':
    'La caméra n’est pas disponible dans ce navigateur. Utilisez la saisie manuelle ci-dessous.',
  'no-camera':
    'Aucune caméra utilisable n’a été trouvée. Utilisez la saisie manuelle ci-dessous.',
  'camera-error':
    'La caméra n’a pas pu être démarrée. Utilisez la saisie manuelle ci-dessous puis réessayez.',
  detected: 'Code QR détecté. Vérification de l’accès en cours…',
};

function errorCodeFromUnknown(error: unknown): QrCameraErrorCode {
  if (typeof error === 'object' && error !== null && 'code' in error) {
    const code = (error as { code?: unknown }).code;
    if (
      code === 'permission-denied' ||
      code === 'not-supported' ||
      code === 'no-camera' ||
      code === 'camera-error'
    ) {
      return code;
    }
  }
  return 'camera-error';
}

export function QrCameraScanner({
  disabled = false,
  onDetected,
  onStatusChange,
}: QrCameraScannerProps) {
  const videoRef = useRef<HTMLVideoElement>(null);
  const handleRef = useRef<QrCameraReaderHandle | null>(null);
  const detectedRef = useRef(false);
  const [status, setStatus] = useState<QrCameraStatus>('idle');
  const [cameras, setCameras] = useState<QrCameraDevice[]>([]);
  const [selectedCameraId, setSelectedCameraId] = useState('');
  const [torchOn, setTorchOn] = useState(false);
  const [supportsTorch, setSupportsTorch] = useState(false);

  const updateStatus = useCallback(
    (nextStatus: QrCameraStatus) => {
      setStatus(nextStatus);
      onStatusChange?.(nextStatus);
    },
    [onStatusChange]
  );

  const stopCamera = useCallback(() => {
    handleRef.current?.stop();
    handleRef.current = null;
    setTorchOn(false);
    setSupportsTorch(false);
    updateStatus('idle');
  }, [updateStatus]);

  const startCamera = useCallback(
    async (requestedDeviceId?: string) => {
      if (disabled || !videoRef.current) return;

      handleRef.current?.stop();
      handleRef.current = null;
      detectedRef.current = false;
      updateStatus('starting');

      try {
        const availableCameras = await listQrCameras();
        if (availableCameras.length === 0) {
          throw { code: 'no-camera' };
        }

        setCameras(availableCameras);
        const deviceId = requestedDeviceId || selectedCameraId || availableCameras[0].deviceId;
        setSelectedCameraId(deviceId);
        const handle = await startQrCamera({
          video: videoRef.current,
          deviceId,
          onDetected: (value) => {
            if (detectedRef.current) return;
            detectedRef.current = true;
            handleRef.current?.stop();
            updateStatus('detected');
            onDetected(value);
          },
          onError: (code) => updateStatus(code),
        });
        handleRef.current = handle;
        setSupportsTorch(handle.supportsTorch);
        updateStatus('scanning');
      } catch (error) {
        updateStatus(errorCodeFromUnknown(error));
      }
    },
    [disabled, onDetected, selectedCameraId, updateStatus]
  );

  useEffect(() => {
    return () => {
      handleRef.current?.stop();
      handleRef.current = null;
    };
  }, []);

  const isActive = status === 'starting' || status === 'scanning';

  return (
    <section className="space-y-4 rounded-2xl border border-[var(--hg-line)] bg-[var(--hg-surface)] p-4 sm:p-5" aria-label="Scanner QR caméra">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <p className="text-xs font-semibold uppercase tracking-[0.14em] text-[var(--hg-ink)]">
            Scanner avec la caméra
          </p>
          <p className="mt-1 text-xs leading-5 text-[var(--hg-muted)]">
            Cadrez le QR de l’invitation dans la zone de lecture.
          </p>
        </div>
        <div className="flex flex-wrap items-center gap-2">
          {status === 'scanning' && supportsTorch && (
            <button
              type="button"
              onClick={() => {
                const handle = handleRef.current;
                if (!handle) return;
                void handle.setTorch(!torchOn).then((supported) => {
                  if (supported) setTorchOn((current) => !current);
                });
              }}
              className="inline-flex min-h-10 items-center gap-2 rounded-xl border border-[var(--hg-line)] bg-white px-3 py-2 text-xs font-semibold text-[var(--hg-muted)] hover:border-[var(--hg-brand)] hover:bg-[var(--hg-brand-soft)] hover:text-[var(--hg-ink)]"
              aria-pressed={torchOn}
            >
              <Flashlight className="h-4 w-4" aria-hidden="true" />
              {torchOn ? 'Éteindre la lampe' : 'Allumer la lampe'}
            </button>
          )}
          {status === 'scanning' ? (
            <button
              type="button"
              onClick={stopCamera}
              className="inline-flex min-h-10 items-center gap-2 rounded-xl border border-[var(--hg-line)] bg-white px-3 py-2 text-xs font-semibold text-[var(--hg-muted)] hover:border-[var(--hg-brand)] hover:bg-[var(--hg-brand-soft)] hover:text-[var(--hg-ink)]"
            >
              <CameraOff className="h-4 w-4" aria-hidden="true" />
              Arrêter la caméra
            </button>
          ) : (
            <button
              type="button"
              onClick={() => void startCamera()}
              disabled={disabled || status === 'detected' || status === 'starting'}
              className="inline-flex min-h-10 items-center gap-2 rounded-xl bg-[var(--hg-brand)] px-3 py-2 text-xs font-semibold text-white hover:bg-[var(--hg-brand-strong)] disabled:cursor-not-allowed disabled:opacity-60"
            >
              {status === 'starting' ? (
                <Loader2 className="h-4 w-4 animate-spin" aria-hidden="true" />
              ) : (
                <Camera className="h-4 w-4" aria-hidden="true" />
              )}
              {status === 'starting' ? 'Activation…' : 'Activer la caméra'}
            </button>
          )}
        </div>
      </div>

      {cameras.length > 1 && isActive && (
        <label className="block text-xs font-semibold text-[var(--hg-ink)]" htmlFor="qr-camera-select">
          Caméra utilisée
          <select
            id="qr-camera-select"
            value={selectedCameraId}
            onChange={(event) => {
              setSelectedCameraId(event.target.value);
              void startCamera(event.target.value);
            }}
            className="mt-1.5 block min-h-10 w-full rounded-xl border border-[var(--hg-line)] bg-white px-3 text-sm font-normal text-[var(--hg-ink)] outline-none focus:border-[var(--hg-brand)] focus:ring-4 focus:ring-[var(--hg-brand)]/10 sm:max-w-sm"
          >
            {cameras.map((camera) => (
              <option key={camera.deviceId} value={camera.deviceId}>
                {camera.label}
              </option>
            ))}
          </select>
        </label>
      )}

      <div className="relative aspect-video min-h-40 overflow-hidden rounded-xl border border-[var(--hg-ink)] bg-[var(--hg-ink)] sm:min-h-56">
        <video
          ref={videoRef}
          className="h-full w-full object-cover"
          muted
          playsInline
          aria-label="Aperçu de la caméra pour scanner un code QR"
        />
        {!isActive && (
          <div className="absolute inset-0 flex flex-col items-center justify-center gap-2 bg-[var(--hg-ink)]/90 px-4 text-center text-white">
            {status === 'detected' ? (
              <RefreshCw className="h-6 w-6" aria-hidden="true" />
            ) : (
              <Camera className="h-6 w-6" aria-hidden="true" />
            )}
            <span className="text-xs">{STATUS_COPY[status] || 'La caméra est inactive.'}</span>
          </div>
        )}
      </div>

      {STATUS_COPY[status] && status !== 'detected' && status !== 'idle' && (
        <p role="alert" className="text-xs text-amber-800" aria-live="polite">
          {STATUS_COPY[status]}
        </p>
      )}
      {status === 'detected' && (
        <p className="text-xs text-[var(--hg-muted)]" aria-live="polite">
          {STATUS_COPY.detected}
        </p>
      )}
      <p role="status" aria-live="polite" className="sr-only">
        {STATUS_COPY[status] || 'La caméra est inactive.'}
      </p>
    </section>
  );
}
