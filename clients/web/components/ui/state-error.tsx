import React from 'react';
import { AlertTriangle, RefreshCw } from 'lucide-react';
import { ApiError } from '@/lib/api/errors';

interface StateErrorProps {
  error: Error | ApiError | null | unknown;
  onRetry?: () => void;
  title?: string;
  isRetrying?: boolean;
}

export function StateError({
  error,
  onRetry,
  title = 'Une erreur est survenue',
  isRetrying = false,
}: StateErrorProps) {
  let message = 'Une erreur inattendue est survenue.';
  let code: string | undefined;
  let requestId: string | undefined;

  if (error instanceof ApiError) {
    message = error.userFriendlyMessage;
    code = error.code;
    requestId = error.requestId;
  } else if (error instanceof Error) {
    message = error.message;
  }

  return (
    <div
      role="alert"
      className="rounded-2xl border border-rose-200 bg-rose-50/70 p-5 text-rose-900"
    >
      <div className="flex items-start gap-3">
        <AlertTriangle
          className="mt-0.5 h-5 w-5 shrink-0 text-rose-700"
          aria-hidden="true"
        />
        <div className="flex-1">
          <h3 className="text-sm font-semibold text-rose-950">{title}</h3>
          <p className="mt-1 text-sm text-rose-800">{message}</p>
          {(code || requestId) && (
            <div className="mt-2 flex flex-wrap gap-x-4 text-xs font-mono text-rose-700">
              {code && <span>Code : {code}</span>}
              {requestId && <span>ID requête : {requestId}</span>}
            </div>
          )}

          {onRetry && (
            <div className="mt-4">
              <button
                type="button"
                onClick={onRetry}
                disabled={isRetrying}
                className="inline-flex min-h-10 items-center gap-1.5 rounded-xl border border-rose-300 bg-white px-3.5 py-1.5 text-xs font-semibold text-rose-900 hover:bg-rose-100 disabled:opacity-60"
              >
                <RefreshCw
                  className={`h-3.5 w-3.5 ${isRetrying ? 'animate-spin' : ''}`}
                  aria-hidden="true"
                />
                Réessayer
              </button>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
