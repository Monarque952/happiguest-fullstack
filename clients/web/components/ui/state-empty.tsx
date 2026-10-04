import React from 'react';
import { LucideIcon, Inbox } from 'lucide-react';

interface StateEmptyProps {
  title: string;
  description: string;
  icon?: LucideIcon;
  action?: {
    label: string;
    onClick: () => void;
  };
}

export function StateEmpty({
  title,
  description,
  icon: Icon = Inbox,
  action,
}: StateEmptyProps) {
  return (
    <div className="flex min-h-56 flex-col items-center justify-center rounded-2xl border border-dashed border-[var(--hg-line)] bg-[var(--hg-surface-raised)] p-12 text-center">
      <div className="flex h-12 w-12 items-center justify-center rounded-full bg-[var(--hg-brand-soft)] text-[var(--hg-brand)]">
        <Icon className="h-6 w-6" aria-hidden="true" />
      </div>
      <h3 className="mt-4 text-base font-semibold text-[var(--hg-ink)]">{title}</h3>
      <p className="mt-2 max-w-md text-sm leading-6 text-[var(--hg-muted)]">{description}</p>
      {action && (
        <div className="mt-5">
          <button
            type="button"
            onClick={action.onClick}
            className="min-h-10 rounded-xl bg-[var(--hg-brand)] px-4 py-2 text-sm font-semibold text-white hover:bg-[var(--hg-brand-strong)]"
          >
            {action.label}
          </button>
        </div>
      )}
    </div>
  );
}
