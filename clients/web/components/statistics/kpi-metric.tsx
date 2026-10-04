import React from 'react';
import { LucideIcon } from 'lucide-react';

interface KpiMetricProps {
  label: string;
  value: number | string;
  subValue?: string;
  icon: LucideIcon;
  variant?: 'default' | 'success' | 'warning' | 'danger';
}

export function KpiMetric({
  label,
  value,
  subValue,
  icon: Icon,
  variant = 'default',
}: KpiMetricProps) {
  const borderVariants = {
    default: 'border-[var(--hg-line)] border-l-[var(--hg-brand)]',
    success: 'border-[var(--hg-line)] border-l-[var(--hg-success)]',
    warning: 'border-[var(--hg-line)] border-l-[var(--hg-warning)]',
    danger: 'border-[var(--hg-line)] border-l-[var(--hg-danger)]',
  };

  const iconVariants = {
    default: 'text-[var(--hg-brand)]',
    success: 'text-emerald-700',
    warning: 'text-amber-700',
    danger: 'text-rose-700',
  };

  return (
    <div
      className={`rounded-2xl border bg-[var(--hg-surface-raised)] p-4 shadow-[var(--hg-shadow-soft)] border-l-4 ${borderVariants[variant]}`}
    >
      <div className="flex items-center justify-between">
        <span className="text-xs font-semibold uppercase tracking-[0.14em] text-[var(--hg-muted)]">
          {label}
        </span>
        <Icon className={`h-4 w-4 ${iconVariants[variant]}`} aria-hidden="true" />
      </div>
      <div className="mt-2 flex items-baseline gap-2">
        <span className="font-mono text-2xl font-bold tracking-tight text-[var(--hg-ink)] sm:text-3xl">
          {value}
        </span>
        {subValue && (
          <span className="text-xs text-[var(--hg-muted)]">{subValue}</span>
        )}
      </div>
    </div>
  );
}
