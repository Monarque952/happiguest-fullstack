'use client';

import React from 'react';
import { Plus, Trash2, User } from 'lucide-react';
import { GuestInput } from '@/types/invitation.types';

interface GuestListEditorProps {
  guests: GuestInput[];
  onChange: (guests: GuestInput[]) => void;
  maxCapacity?: number;
  disabled?: boolean;
}

export function GuestListEditor({
  guests,
  onChange,
  maxCapacity,
  disabled = false,
}: GuestListEditorProps) {
  const handleNameChange = (index: number, newName: string) => {
    const updated = [...guests];
    updated[index] = { ...updated[index], name: newName };
    onChange(updated);
  };

  const handleAddGuest = () => {
    if (maxCapacity && guests.length >= maxCapacity) return;
    onChange([...guests, { id: null, name: '' }]);
  };

  const handleRemoveGuest = (index: number) => {
    const updated = guests.filter((_, i) => i !== index);
    onChange(updated);
  };

  return (
    <div className="space-y-3">
      <div className="flex items-center justify-between">
        <label className="block text-xs font-semibold uppercase tracking-wider text-slate-700">
          Liste nominative des invités ({guests.length}
          {maxCapacity ? ` / ${maxCapacity}` : ''})
        </label>
        <button
          type="button"
          onClick={handleAddGuest}
          disabled={disabled || (maxCapacity !== undefined && guests.length >= maxCapacity)}
          className="inline-flex items-center gap-1 border border-slate-300 bg-white px-2.5 py-1 text-xs font-medium text-slate-700 hover:bg-slate-50 disabled:opacity-50"
        >
          <Plus className="h-3.5 w-3.5" aria-hidden="true" />
          Ajouter un invité
        </button>
      </div>

      {guests.length === 0 ? (
        <p className="border border-dashed border-slate-200 bg-slate-50 p-3 text-center text-xs text-slate-500">
          Aucun invité nominatif spécifié. L'accès sera comptabilisé selon la
          capacité.
        </p>
      ) : (
        <div className="space-y-2">
          {guests.map((guest, idx) => (
            <div
              key={guest.id || `temp-${idx}`}
              className="flex items-center gap-2 border border-slate-200 bg-white p-2"
            >
              <User className="h-4 w-4 shrink-0 text-slate-400" aria-hidden="true" />
              <input
                type="text"
                value={guest.name}
                onChange={(e) => handleNameChange(idx, e.target.value)}
                disabled={disabled}
                placeholder={`Nom et prénom de l'invité ${idx + 1}`}
                className="flex-1 bg-transparent text-xs text-slate-900 placeholder-slate-400 outline-none"
              />
              {guest.id && (
                <span className="font-mono text-[10px] text-slate-400">
                  ID: {guest.id.slice(0, 8)}…
                </span>
              )}
              <button
                type="button"
                onClick={() => handleRemoveGuest(idx)}
                disabled={disabled}
                className="p-1 text-slate-400 hover:text-rose-600 disabled:opacity-50"
                title="Supprimer cet invité"
                aria-label={`Supprimer l'invité ${idx + 1}`}
              >
                <Trash2 className="h-3.5 w-3.5" aria-hidden="true" />
              </button>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
