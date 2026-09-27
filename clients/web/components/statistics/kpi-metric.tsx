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
    default: 'border-slate-200 border-l-slate-900',
    success: 'border-slate-200 border-l-emerald-600',
    warning: 'border-slate-200 border-l-amber-600',
    danger: 'border-slate-200 border-l-rose-600',
  };

  const iconVariants = {
    default: 'text-slate-700',
    success: 'text-emerald-700',
    warning: 'text-amber-700',
    danger: 'text-rose-700',
  };

  return (
    <div
      className={`border bg-white p-4 border-l-4 ${borderVariants[variant]}`}
    >
      <div className="flex items-center justify-between">
        <span className="text-xs font-semibold uppercase tracking-wider text-slate-500">
          {label}
        </span>
        <Icon className={`h-4 w-4 ${iconVariants[variant]}`} aria-hidden="true" />
      </div>
      <div className="mt-2 flex items-baseline gap-2">
        <span className="font-mono text-2xl font-bold tracking-tight text-slate-900 sm:text-3xl">
          {value}
        </span>
        {subValue && (
          <span className="text-xs text-slate-500">{subValue}</span>
        )}
      </div>
    </div>
  );
}
