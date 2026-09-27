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
    <div className="flex flex-col items-center justify-center border border-dashed border-slate-300 bg-white p-12 text-center">
      <div className="flex h-12 w-12 items-center justify-center border border-slate-200 bg-slate-50 text-slate-600">
        <Icon className="h-6 w-6" aria-hidden="true" />
      </div>
      <h3 className="mt-4 text-base font-semibold text-slate-900">{title}</h3>
      <p className="mt-1 max-w-md text-sm text-slate-500">{description}</p>
      {action && (
        <div className="mt-5">
          <button
            type="button"
            onClick={action.onClick}
            className="border border-slate-900 bg-slate-900 px-4 py-2 text-sm font-medium text-white hover:bg-slate-800"
          >
            {action.label}
          </button>
        </div>
      )}
    </div>
  );
}
