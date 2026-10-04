'use client';

import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { Archive, Building2, Plus, RefreshCw, RotateCcw } from 'lucide-react';
import { AppLayout } from '@/components/layout/app-layout';
import { PageHeader } from '@/components/ui/page-header';
import { StateEmpty } from '@/components/ui/state-empty';
import { StateError } from '@/components/ui/state-error';
import { StateLoading } from '@/components/ui/state-loading';
import { ConfirmActionPanel } from '@/components/ui/confirm-action-panel';
import { eventsService } from '@/lib/api/events.service';
import { Organization, UpdateOrganizationRequest } from '@/types/organization.types';

const initialForm: UpdateOrganizationRequest = { name: '', slug: '' };

export default function OrganizationsPage() {
  const queryClient = useQueryClient();
  const [editing, setEditing] = useState<Organization | null>(null);
  const [form, setForm] = useState(initialForm);
  const [newForm, setNewForm] = useState(initialForm);
  const [organizationToChange, setOrganizationToChange] = useState<Organization | null>(null);

  const organizationsQuery = useQuery({
    queryKey: ['organizations'],
    queryFn: () => eventsService.getOrganizations(),
  });

  const refresh = () => queryClient.invalidateQueries({ queryKey: ['organizations'] });
  const createMutation = useMutation({
    mutationFn: () => eventsService.createOrganization(newForm),
    onSuccess: () => {
      setNewForm(initialForm);
      refresh();
    },
  });
  const updateMutation = useMutation({
    mutationFn: () => eventsService.updateOrganization(editing!.id, form),
    onSuccess: () => {
      setEditing(null);
      refresh();
    },
  });
  const lifecycleMutation = useMutation({
    mutationFn: (organization: Organization) =>
      organization.status === 'ACTIVE'
        ? eventsService.archiveOrganization(organization.id)
        : eventsService.restoreOrganization(organization.id),
    onSuccess: () => {
      setOrganizationToChange(null);
      refresh();
    },
  });

  const organizations = organizationsQuery.data || [];

  return (
    <AppLayout allowedRoles={['ADMIN']}>
      <PageHeader
        title="Organisations"
        description="Pilotez les espaces de travail et leur disponibilité pour les événements. L’archivage reste réversible."
        actions={
          <button
            type="button"
            onClick={() => organizationsQuery.refetch()}
            disabled={organizationsQuery.isFetching}
            className="inline-flex min-h-10 items-center justify-center gap-1.5 border border-[var(--hg-line)] bg-white px-3 py-1.5 text-xs font-medium text-[var(--hg-ink)] hover:bg-[var(--hg-surface)] disabled:opacity-50"
          >
            <RefreshCw className={`h-3.5 w-3.5 ${organizationsQuery.isFetching ? 'animate-spin' : ''}`} />
            Actualiser
          </button>
        }
      />

      <div className="mt-6 space-y-5">
        <section className="border border-[var(--hg-line)] bg-white p-5">
          <div className="mb-4 flex items-center gap-2">
            <Plus className="h-4 w-4 text-[var(--hg-muted)]" aria-hidden="true" />
            <h2 className="text-sm font-semibold text-[var(--hg-ink)]">Créer une organisation</h2>
          </div>
          <form
            className="grid gap-3 sm:grid-cols-[1fr_1fr_auto]"
            onSubmit={(event) => {
              event.preventDefault();
              createMutation.mutate();
            }}
          >
            <input
              required
              value={newForm.name}
              onChange={(event) => setNewForm({ ...newForm, name: event.target.value })}
              placeholder="Nom affiché"
              className="min-h-10 border border-[var(--hg-line)] px-3 text-sm outline-none focus:border-[var(--hg-brand)]"
            />
            <input
              required
              value={newForm.slug}
              onChange={(event) => setNewForm({ ...newForm, slug: event.target.value })}
              placeholder="identifiant-court"
              className="min-h-10 border border-[var(--hg-line)] px-3 text-sm outline-none focus:border-[var(--hg-brand)]"
            />
            <button
              type="submit"
              disabled={createMutation.isPending}
              className="min-h-10 border border-[var(--hg-brand)] bg-[var(--hg-ink)] px-4 text-xs font-semibold uppercase tracking-wider text-white hover:bg-[var(--hg-ink-soft)] disabled:opacity-50"
            >
              Créer
            </button>
          </form>
        </section>

        {editing && (
          <section className="border border-[var(--hg-line)] bg-white p-5">
            <div className="mb-4 flex items-center justify-between">
              <h2 className="text-sm font-semibold text-[var(--hg-ink)]">Modifier {editing.name}</h2>
              <button type="button" onClick={() => setEditing(null)} className="text-xs text-[var(--hg-muted)] hover:text-[var(--hg-ink)]">Fermer</button>
            </div>
            <form
              className="grid gap-3 sm:grid-cols-[1fr_1fr_auto]"
              onSubmit={(event) => {
                event.preventDefault();
                updateMutation.mutate();
              }}
            >
              <input required value={form.name} onChange={(event) => setForm({ ...form, name: event.target.value })} className="min-h-10 border border-[var(--hg-line)] px-3 text-sm" />
              <input required value={form.slug} onChange={(event) => setForm({ ...form, slug: event.target.value })} className="min-h-10 border border-[var(--hg-line)] px-3 text-sm" />
              <button type="submit" disabled={updateMutation.isPending} className="min-h-10 bg-[var(--hg-ink)] px-4 text-xs font-semibold uppercase tracking-wider text-white disabled:opacity-50">Enregistrer</button>
            </form>
          </section>
        )}

        {organizationToChange && (
          <ConfirmActionPanel
            title={`${organizationToChange.status === 'ACTIVE' ? 'Archiver' : 'Restaurer'} ${organizationToChange.name} ?`}
            description={organizationToChange.status === 'ACTIVE'
              ? 'Les nouveaux événements et modifications métier seront bloqués. Les données et l’audit restent conservés.'
              : 'L’organisation redeviendra disponible pour les opérations autorisées.'}
            confirmLabel={organizationToChange.status === 'ACTIVE' ? 'Archiver l’organisation' : 'Restaurer l’organisation'}
            isDestructive={organizationToChange.status === 'ACTIVE'}
            isLoading={lifecycleMutation.isPending}
            onConfirm={() => lifecycleMutation.mutate(organizationToChange)}
            onCancel={() => setOrganizationToChange(null)}
          />
        )}

        {organizationsQuery.error && <StateError error={organizationsQuery.error} title="Impossible de charger les organisations" onRetry={() => organizationsQuery.refetch()} isRetrying={organizationsQuery.isFetching} />}
        {organizationsQuery.isLoading ? (
          <div className="border border-[var(--hg-line)] bg-white p-12"><StateLoading message="Chargement des organisations..." /></div>
        ) : organizations.length === 0 ? (
          <StateEmpty icon={Building2} title="Aucune organisation" description="Créez le premier espace de travail pour commencer à préparer des événements." />
        ) : (
          <div className="overflow-x-auto border border-[var(--hg-line)] bg-white">
            <table className="min-w-full text-left text-sm">
              <thead className="border-b border-[var(--hg-line)] bg-[var(--hg-surface)] text-xs uppercase tracking-wider text-[var(--hg-muted)]">
                <tr><th className="px-4 py-3">Organisation</th><th className="px-4 py-3">Identifiant</th><th className="px-4 py-3">État</th><th className="px-4 py-3 text-right">Actions</th></tr>
              </thead>
              <tbody className="divide-y divide-[var(--hg-line)]">
                {organizations.map((organization) => (
                  <tr key={organization.id} className="align-middle">
                    <td className="px-4 py-4 font-medium text-[var(--hg-ink)]">{organization.name}</td>
                    <td className="px-4 py-4 font-mono text-xs text-[var(--hg-muted)]">{organization.slug}</td>
                    <td className="px-4 py-4"><span className={`inline-flex px-2 py-1 text-[11px] font-semibold uppercase tracking-wider ${organization.status === 'ACTIVE' ? 'bg-emerald-50 text-emerald-700' : 'bg-[var(--hg-brand-soft)] text-[var(--hg-muted)]'}`}>{organization.status === 'ACTIVE' ? 'Active' : 'Archivée'}</span></td>
                    <td className="px-4 py-4"><div className="flex justify-end gap-2">
                      <button type="button" onClick={() => { setEditing(organization); setForm({ name: organization.name, slug: organization.slug }); }} className="border border-[var(--hg-line)] px-3 py-1.5 text-xs font-medium text-[var(--hg-ink)] hover:bg-[var(--hg-surface)]">Modifier</button>
                      <button type="button" onClick={() => setOrganizationToChange(organization)} disabled={lifecycleMutation.isPending} className="inline-flex items-center gap-1.5 border border-[var(--hg-line)] px-3 py-1.5 text-xs font-medium text-[var(--hg-ink)] hover:bg-[var(--hg-surface)] disabled:opacity-50">
                        {organization.status === 'ACTIVE' ? <Archive className="h-3.5 w-3.5" /> : <RotateCcw className="h-3.5 w-3.5" />}
                        {organization.status === 'ACTIVE' ? 'Archiver' : 'Restaurer'}
                      </button>
                    </div></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </AppLayout>
  );
}
