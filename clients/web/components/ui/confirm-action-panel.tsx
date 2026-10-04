import React from 'react';
import { AlertCircle, CheckCircle, Loader2 } from 'lucide-react';

interface ConfirmActionPanelProps {
  title: string;
  description: string;
  confirmLabel: string;
  cancelLabel?: string;
  isDestructive?: boolean;
  isLoading?: boolean;
  onConfirm: () => void;
  onCancel: () => void;
  children?: React.ReactNode;
}

export function ConfirmActionPanel({
  title,
  description,
  confirmLabel,
  cancelLabel = 'Annuler',
  isDestructive = false,
  isLoading = false,
  onConfirm,
  onCancel,
  children,
}: ConfirmActionPanelProps) {
  return (
    <div
      role="region"
      aria-label={title}
      className={`border p-5 ${
        isDestructive
          ? 'border-rose-300 bg-rose-50/50'
          : 'border-amber-300 bg-amber-50/50'
      }`}
    >
      <div className="flex items-start gap-3">
        {isDestructive ? (
          <AlertCircle
            className="mt-0.5 h-5 w-5 shrink-0 text-rose-600"
            aria-hidden="true"
          />
        ) : (
          <CheckCircle
            className="mt-0.5 h-5 w-5 shrink-0 text-amber-600"
            aria-hidden="true"
          />
        )}
        <div className="flex-1">
          <h4
            className={`text-sm font-semibold ${
              isDestructive ? 'text-rose-950' : 'text-amber-950'
            }`}
          >
            {title}
          </h4>
          <p
            className={`mt-1 text-sm ${
              isDestructive ? 'text-rose-800' : 'text-amber-800'
            }`}
          >
            {description}
          </p>

          {children && <div className="mt-3">{children}</div>}

          <div className="mt-4 flex flex-wrap items-center gap-2">
            <button
              type="button"
              onClick={onConfirm}
              disabled={isLoading}
              className={`inline-flex items-center gap-1.5 border px-4 py-2 text-xs font-semibold uppercase tracking-wider text-white disabled:opacity-60 ${
                isDestructive
                  ? 'border-rose-700 bg-rose-700 hover:bg-rose-800'
                  : 'border-[var(--hg-brand)] bg-[var(--hg-ink)] hover:bg-[var(--hg-ink-soft)]'
              }`}
            >
              {isLoading && (
                <Loader2
                  className="h-3.5 w-3.5 animate-spin text-white"
                  aria-hidden="true"
                />
              )}
              {confirmLabel}
            </button>
            <button
              type="button"
              onClick={onCancel}
              disabled={isLoading}
              className="border border-[var(--hg-line)] bg-white px-4 py-2 text-xs font-medium text-[var(--hg-ink)] hover:bg-[var(--hg-brand-soft)] disabled:opacity-50"
            >
              {cancelLabel}
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
