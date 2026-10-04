'use client';

import React, { useState, useEffect } from 'react';
import { useForm, Controller, useWatch } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { Loader2, Save, QrCode } from 'lucide-react';
import {
  CreateInvitationRequest,
  GuestInput,
  Invitation,
  InvitationType,
  UpdateInvitationRequest,
} from '@/types/invitation.types';
import { Table } from '@/types/table.types';
import { GuestListEditor } from '@/components/invitations/guest-list-editor';
import { StateError } from '@/components/ui/state-error';

const baseSchema = z.object({
  displayName: z
    .string()
    .min(1, "Le nom ou libellé de l'invitation est requis"),
  type: z.enum(['SINGLE', 'COUPLE', 'GROUP']),
  capacity: z.number().int().min(1, 'La capacité minimale est de 1'),
  tableId: z.string().nullable().optional(),
  phone: z.string().nullable().optional(),
  notes: z.string().nullable().optional(),
  qrValue: z.string().optional(),
});

const createSchema = baseSchema.extend({
  qrValue: z
    .string()
    .min(1, 'Le code QR préexistant est obligatoire pour la création'),
});

type FormValues = {
  displayName: string;
  type: InvitationType;
  capacity: number;
  tableId?: string | null;
  phone?: string | null;
  notes?: string | null;
  qrValue?: string;
};

interface InvitationFormProps {
  initialData?: Invitation;
  tables: Table[];
  onSubmit: (data: CreateInvitationRequest | UpdateInvitationRequest) => Promise<void>;
  isLoading?: boolean;
}

export function InvitationForm({
  initialData,
  tables,
  onSubmit,
  isLoading = false,
}: InvitationFormProps) {
  const isEditing = Boolean(initialData);
  const [apiError, setApiError] = useState<unknown>(null);
  const [guests, setGuests] = useState<GuestInput[]>(() => {
    if (initialData?.guests) {
      return initialData.guests.map((g) => ({ id: g.id, name: g.name }));
    }
    return [];
  });

  const schema = isEditing ? baseSchema : createSchema;

  const {
    register,
    handleSubmit,
    setValue,
    control,
    formState: { errors, isSubmitting },
  } = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: {
      displayName: initialData?.displayName || '',
      type: initialData?.type || 'SINGLE',
      capacity: initialData?.capacity || 1,
      tableId: initialData?.tableId || '',
      phone: initialData?.phone || '',
      notes: initialData?.notes || '',
      qrValue: initialData?.qrValue || '',
    },
  });

  const selectedType = useWatch({ control, name: 'type' });
  const currentCapacity = useWatch({ control, name: 'capacity' });

  // Adjust recommended capacity when type changes on creation
  const handleTypeChange = (newType: InvitationType) => {
    setValue('type', newType);
    if (!isEditing) {
      if (newType === 'SINGLE') {
        setValue('capacity', 1);
      } else if (newType === 'COUPLE') {
        setValue('capacity', 2); // Recommended default, still configurable!
      } else if (newType === 'GROUP' && currentCapacity < 3) {
        setValue('capacity', 3);
      }
    }
  };

  const handleFormSubmit = async (data: FormValues) => {
    setApiError(null);

    // Validate capacity >= admittedCount if editing
    if (initialData && data.capacity < initialData.admittedCount) {
      setApiError(
        new Error(
          `La capacité (${data.capacity}) ne peut pas être inférieure au nombre de personnes déjà admises (${initialData.admittedCount}).`
        )
      );
      return;
    }

    // Filter valid guest names and preserve existing guest IDs
    const sanitizedGuests: GuestInput[] = guests
      .filter((g) => g.name.trim().length > 0)
      .map((g) => ({
        id: g.id || undefined,
        name: g.name.trim(),
      }));

    try {
      if (isEditing) {
        const payload: UpdateInvitationRequest = {
          displayName: data.displayName.trim(),
          type: data.type,
          capacity: Number(data.capacity),
          tableId: data.tableId ? data.tableId : null,
          phone: data.phone?.trim() ? data.phone.trim() : null,
          notes: data.notes?.trim() ? data.notes.trim() : null,
          guests: sanitizedGuests,
        };
        await onSubmit(payload);
      } else {
        const payload: CreateInvitationRequest = {
          qrValue: (data.qrValue || '').trim(),
          displayName: data.displayName.trim(),
          type: data.type,
          capacity: Number(data.capacity),
          tableId: data.tableId ? data.tableId : null,
          phone: data.phone?.trim() ? data.phone.trim() : null,
          notes: data.notes?.trim() ? data.notes.trim() : null,
          guests: sanitizedGuests,
        };
        await onSubmit(payload);
      }
    } catch (err) {
      setApiError(err);
    }
  };

  return (
    <div className="min-w-0 border border-[var(--hg-line)] bg-white p-4 sm:p-6 lg:p-8">
      {Boolean(apiError) && (
        <div className="mb-6">
          <StateError
            error={apiError}
            title="Erreur lors de l'enregistrement de l'invitation"
          />
        </div>
      )}

      <form onSubmit={handleSubmit(handleFormSubmit)} className="space-y-6" noValidate>
        {/* QR Code Section (Create only) */}
        {!isEditing ? (
          <div className="border-b border-[var(--hg-line)] pb-5">
            <label
              htmlFor="qrValue"
              className="block text-xs font-semibold uppercase tracking-wider text-[var(--hg-ink)]"
            >
              Code QR préexistant (Opaque, sensible à la casse, immuable) *
            </label>
            <p className="mt-1 text-xs text-[var(--hg-muted)]">
              Saisissez ou collez la valeur QR exacte de l'invitation imprimée.
              Le client ne génère jamais de QR.
            </p>
            <div className="relative mt-2">
              <span className="pointer-events-none absolute inset-y-0 left-0 flex items-center pl-3 text-[var(--hg-muted)]">
                <QrCode className="h-4 w-4" aria-hidden="true" />
              </span>
              <input
                id="qrValue"
                type="text"
                autoComplete="off"
                disabled={isSubmitting || isLoading}
                {...register('qrValue')}
                placeholder="ex: I1.yCOwiaPXkVxmnoUpqAK-V9kN48_U5IsAoKoyGO0l3Q4"
                className={`block w-full border bg-white py-2 pl-9 pr-3 font-mono text-xs text-[var(--hg-ink)] placeholder:text-[var(--hg-muted)] focus:outline-none ${
                  errors.qrValue
                    ? 'border-rose-500 focus:border-rose-600'
                    : 'border-[var(--hg-line)] focus:border-[var(--hg-brand)]'
                }`}
              />
            </div>
            {errors.qrValue && (
              <p className="mt-1 text-xs text-rose-600">
                {errors.qrValue.message}
              </p>
            )}
          </div>
        ) : (
          <div className="border-b border-[var(--hg-line)] pb-4">
            <div className="flex items-center justify-between text-xs text-[var(--hg-muted)]">
              <span className="font-semibold uppercase tracking-wider">
                Code QR (Immuable)
              </span>
              <span className="font-mono text-[var(--hg-ink)]">
                {initialData?.qrValue || '•••••••• (réservé)'}
              </span>
            </div>
          </div>
        )}

        {/* Display name & Type */}
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
          <div>
            <label
              htmlFor="displayName"
              className="block text-xs font-semibold uppercase tracking-wider text-[var(--hg-ink)]"
            >
              Nom / Libellé de l'invitation *
            </label>
            <input
              id="displayName"
              type="text"
              disabled={isSubmitting || isLoading}
              {...register('displayName')}
              placeholder="ex: Famille Tshisekedi, M. Albert Mukendi..."
              className={`mt-1.5 block w-full border bg-white px-3 py-2 text-xs text-[var(--hg-ink)] placeholder:text-[var(--hg-muted)] focus:outline-none ${
                errors.displayName
                  ? 'border-rose-500 focus:border-rose-600'
                  : 'border-[var(--hg-line)] focus:border-[var(--hg-brand)]'
              }`}
            />
            {errors.displayName && (
              <p className="mt-1 text-xs text-rose-600">
                {errors.displayName.message}
              </p>
            )}
          </div>

          <div>
            <label className="block text-xs font-semibold uppercase tracking-wider text-[var(--hg-ink)]">
              Type d'invitation *
            </label>
            <div className="mt-1.5 grid grid-cols-1 gap-2 min-[380px]:grid-cols-3">
              {(['SINGLE', 'COUPLE', 'GROUP'] as InvitationType[]).map((t) => (
                <button
                  key={t}
                  type="button"
                  onClick={() => handleTypeChange(t)}
                  className={`border py-2 text-xs font-medium transition-colors ${
                    selectedType === t
                      ? 'border-[var(--hg-brand)] bg-[var(--hg-ink)] text-white'
                      : 'border-[var(--hg-line)] bg-white text-[var(--hg-ink)] hover:bg-[var(--hg-surface)]'
                  }`}
                >
                  {t}
                </button>
              ))}
            </div>
          </div>
        </div>

        {/* Capacity & Table */}
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
          <div>
            <label
              htmlFor="capacity"
              className="block text-xs font-semibold uppercase tracking-wider text-[var(--hg-ink)]"
            >
              Capacité autorisée (nombre de personnes) *
            </label>
            <input
              id="capacity"
              type="number"
              min={1}
              disabled={isSubmitting || isLoading}
              {...register('capacity', { valueAsNumber: true })}
              className={`mt-1.5 block w-full border bg-white px-3 py-2 text-xs text-[var(--hg-ink)] focus:outline-none ${
                errors.capacity
                  ? 'border-rose-500 focus:border-rose-600'
                  : 'border-[var(--hg-line)] focus:border-[var(--hg-brand)]'
              }`}
            />
            {isEditing && initialData && (
              <p className="mt-1 text-[11px] text-[var(--hg-muted)]">
                Déjà admises : {initialData.admittedCount} personne(s). La capacité
                doit être $\ge$ {initialData.admittedCount}.
              </p>
            )}
            {errors.capacity && (
              <p className="mt-1 text-xs text-rose-600">
                {errors.capacity.message}
              </p>
            )}
          </div>

          <div>
            <label
              htmlFor="tableId"
              className="block text-xs font-semibold uppercase tracking-wider text-[var(--hg-ink)]"
            >
              Table assignée (optionnelle)
            </label>
            <select
              id="tableId"
              disabled={isSubmitting || isLoading}
              {...register('tableId')}
              className="mt-1.5 block w-full border border-[var(--hg-line)] bg-white px-3 py-2 text-xs text-[var(--hg-ink)] focus:border-[var(--hg-brand)] focus:outline-none"
            >
              <option value="">Aucune table assignée</option>
              {tables.map((tbl) => (
                <option key={tbl.id} value={tbl.id}>
                  {tbl.name}{' '}
                  {tbl.capacity
                    ? `(${tbl.assignedGuestsCount} / ${tbl.capacity} places)`
                    : ''}
                </option>
              ))}
            </select>
          </div>
        </div>

        {/* Phone & Notes */}
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
          <div>
            <label
              htmlFor="phone"
              className="block text-xs font-semibold uppercase tracking-wider text-[var(--hg-ink)]"
            >
              Numéro de téléphone
            </label>
            <input
              id="phone"
              type="tel"
              disabled={isSubmitting || isLoading}
              {...register('phone')}
              placeholder="ex: +243 840 855 547"
              className="mt-1.5 block w-full border border-[var(--hg-line)] bg-white px-3 py-2 text-xs text-[var(--hg-ink)] placeholder:text-[var(--hg-muted)] focus:border-[var(--hg-brand)] focus:outline-none"
            />
          </div>

          <div>
            <label
              htmlFor="notes"
              className="block text-xs font-semibold uppercase tracking-wider text-[var(--hg-ink)]"
            >
              Notes / Remarques opérationnelles
            </label>
            <input
              id="notes"
              type="text"
              disabled={isSubmitting || isLoading}
              {...register('notes')}
              placeholder="ex: Protocole VIP, accès parking Nord..."
              className="mt-1.5 block w-full border border-[var(--hg-line)] bg-white px-3 py-2 text-xs text-[var(--hg-ink)] placeholder:text-[var(--hg-muted)] focus:border-[var(--hg-brand)] focus:outline-none"
            />
          </div>
        </div>

        {/* Guest List Editor */}
        <div className="border-t border-[var(--hg-line)] pt-5">
          <GuestListEditor
            guests={guests}
            onChange={setGuests}
            maxCapacity={Number(currentCapacity) || undefined}
            disabled={isSubmitting || isLoading}
          />
        </div>

        {/* Action button */}
        <div className="flex flex-col-reverse items-stretch justify-end gap-3 border-t border-[var(--hg-line)] pt-5 sm:flex-row sm:items-center">
          <button
            type="submit"
            disabled={isSubmitting || isLoading}
            className="inline-flex min-h-11 w-full items-center justify-center gap-2 border border-[var(--hg-brand)] bg-[var(--hg-ink)] px-6 py-2.5 text-xs font-semibold uppercase tracking-wider text-white hover:bg-[var(--hg-ink-soft)] disabled:opacity-60 sm:w-auto"
          >
            {isSubmitting || isLoading ? (
              <>
                <Loader2 className="h-4 w-4 animate-spin" aria-hidden="true" />
                <span>Enregistrement en cours...</span>
              </>
            ) : (
              <>
                <Save className="h-4 w-4" aria-hidden="true" />
                <span>
                  {isEditing ? "Enregistrer les modifications" : "Créer l'invitation"}
                </span>
              </>
            )}
          </button>
        </div>
      </form>
    </div>
  );
}
