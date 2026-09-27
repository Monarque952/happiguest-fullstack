'use client';

import React, { useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { Loader2, Save } from 'lucide-react';
import { Table, TableRequest } from '@/types/table.types';
import { StateError } from '@/components/ui/state-error';

const tableSchema = z.object({
  name: z.string().min(1, 'Le nom de la table est obligatoire'),
  capacity: z
    .number()
    .int()
    .min(1, 'La capacité minimale est de 1 place')
    .nullable()
    .optional(),
  notes: z.string().nullable().optional(),
});

type TableFormData = z.infer<typeof tableSchema>;

interface TableFormProps {
  initialData?: Table;
  onSubmit: (data: TableRequest) => Promise<void>;
  isLoading?: boolean;
}

export function TableForm({
  initialData,
  onSubmit,
  isLoading = false,
}: TableFormProps) {
  const isEditing = Boolean(initialData);
  const [apiError, setApiError] = useState<unknown>(null);

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<TableFormData>({
    resolver: zodResolver(tableSchema),
    defaultValues: {
      name: initialData?.name || '',
      capacity: initialData?.capacity || null,
      notes: initialData?.notes || '',
    },
  });

  const handleFormSubmit = async (data: TableFormData) => {
    setApiError(null);
    try {
      const payload: TableRequest = {
        name: data.name.trim(),
        capacity: data.capacity !== undefined ? data.capacity : null,
        notes: data.notes?.trim() ? data.notes.trim() : null,
      };
      await onSubmit(payload);
    } catch (err) {
      setApiError(err);
    }
  };

  return (
    <div className="min-w-0 border border-slate-200 bg-white p-4 sm:p-6 lg:p-8">
      {Boolean(apiError) && (
        <div className="mb-6">
          <StateError
            error={apiError}
            title="Erreur lors de l'enregistrement de la table"
          />
        </div>
      )}

      <form onSubmit={handleSubmit(handleFormSubmit)} className="space-y-5" noValidate>
        <div>
          <label
            htmlFor="name"
            className="block text-xs font-semibold uppercase tracking-wider text-slate-700"
          >
            Nom ou Numéro de la Table *
          </label>
          <input
            id="name"
            type="text"
            disabled={isSubmitting || isLoading}
            {...register('name')}
            placeholder="ex: Table VIP 1, Table Honneur, Table 12..."
            className={`mt-1.5 block w-full border bg-white px-3 py-2 text-xs text-slate-900 placeholder-slate-400 focus:outline-none ${
              errors.name
                ? 'border-rose-500 focus:border-rose-600'
                : 'border-slate-300 focus:border-slate-900'
            }`}
          />
          {errors.name && (
            <p className="mt-1 text-xs text-rose-600">{errors.name.message}</p>
          )}
        </div>

        <div>
          <label
            htmlFor="capacity"
            className="block text-xs font-semibold uppercase tracking-wider text-slate-700"
          >
            Capacité maximale (places assises)
          </label>
          <input
            id="capacity"
            type="number"
            min={1}
            disabled={isSubmitting || isLoading}
            {...register('capacity', {
              setValueAs: (v) => (v === '' || v === null || isNaN(Number(v)) ? null : Number(v)),
            })}
            placeholder="Laisser vide pour illimitée"
            className="mt-1.5 block w-full border border-slate-300 bg-white px-3 py-2 text-xs text-slate-900 placeholder-slate-400 focus:border-slate-900 focus:outline-none"
          />
          <p className="mt-1 text-[11px] text-slate-500">
            Laisser vide si la table ne dispose pas d'une limite fixe de convives.
          </p>
          {errors.capacity && (
            <p className="mt-1 text-xs text-rose-600">
              {errors.capacity.message}
            </p>
          )}
        </div>

        <div>
          <label
            htmlFor="notes"
            className="block text-xs font-semibold uppercase tracking-wider text-slate-700"
          >
            Remarques / Emplacement
          </label>
          <input
            id="notes"
            type="text"
            disabled={isSubmitting || isLoading}
            {...register('notes')}
            placeholder="ex: Près de l'estrade, terrasse extérieure..."
            className="mt-1.5 block w-full border border-slate-300 bg-white px-3 py-2 text-xs text-slate-900 placeholder-slate-400 focus:border-slate-900 focus:outline-none"
          />
        </div>

        <div className="flex flex-col-reverse items-stretch justify-end border-t border-slate-200 pt-5 sm:flex-row sm:items-center">
          <button
            type="submit"
            disabled={isSubmitting || isLoading}
            className="inline-flex min-h-11 w-full items-center justify-center gap-2 border border-slate-900 bg-slate-900 px-6 py-2.5 text-xs font-semibold uppercase tracking-wider text-white hover:bg-slate-800 disabled:opacity-60 sm:w-auto"
          >
            {isSubmitting || isLoading ? (
              <>
                <Loader2 className="h-4 w-4 animate-spin" aria-hidden="true" />
                <span>Enregistrement...</span>
              </>
            ) : (
              <>
                <Save className="h-4 w-4" aria-hidden="true" />
                <span>
                  {isEditing ? 'Enregistrer les modifications' : 'Créer la table'}
                </span>
              </>
            )}
          </button>
        </div>
      </form>
    </div>
  );
}
