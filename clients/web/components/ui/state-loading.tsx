import React from 'react';
import { Loader2 } from 'lucide-react';

interface StateLoadingProps {
  message?: string;
}

export function StateLoading({
  message = 'Chargement en cours...',
}: StateLoadingProps) {
  return (
    <div
      role="status"
      aria-live="polite"
      className="flex flex-col items-center justify-center p-8 text-center"
    >
      <Loader2
        className="h-7 w-7 animate-spin text-[var(--hg-brand)]"
        aria-hidden="true"
      />
      <span className="mt-3 text-sm font-medium text-[var(--hg-muted)]">{message}</span>
    </div>
  );
}
