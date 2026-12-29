'use client';

import React, { useState } from 'react';
import { BarChart3, CheckCircle2, Clock3, Loader2, Save, ShieldCheck, Users, XCircle } from 'lucide-react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { invitationAnalyticsService } from '@/lib/api/invitation-analytics.service';
import { PublicEventSettingsRequest } from '@/types/invitation-analytics.types';
import { StateError } from '@/components/ui/state-error';

interface InvitationAnalyticsPanelProps {
  eventId: string;
}

function Metric({ label, value, icon: Icon, tone = 'default' }: { label: string; value: number; icon: React.ComponentType<{ className?: string; 'aria-hidden'?: boolean | 'true' | 'false' }>; tone?: 'default' | 'success' | 'warning' }) {
  const tones = { default: 'bg-[var(--hg-brand-soft)] text-[var(--hg-brand)]', success: 'bg-emerald-50 text-emerald-700', warning: 'bg-amber-50 text-amber-700' };
  return <div className="rounded-xl border border-[var(--hg-line)] bg-white p-4"><div className={`flex h-9 w-9 items-center justify-center rounded-lg ${tones[tone]}`}><Icon className="h-4 w-4" aria-hidden="true" /></div><p className="mt-3 text-[11px] font-semibold uppercase tracking-[0.12em] text-[var(--hg-muted)]">{label}</p><p className="mt-1 text-2xl font-semibold text-[var(--hg-ink)]">{value}</p></div>;
}

export function InvitationAnalyticsPanel({ eventId }: InvitationAnalyticsPanelProps) {
  const queryClient = useQueryClient();
  const [draft, setDraft] = useState<PublicEventSettingsRequest | null>(null);
  const [saved, setSaved] = useState(false);
  const analytics = useQuery({ queryKey: ['invitation-analytics', eventId], queryFn: () => invitationAnalyticsService.getAnalytics(eventId) });
  const rsvp = useQuery({ queryKey: ['rsvp-summary', eventId], queryFn: () => invitationAnalyticsService.getRsvpSummary(eventId) });
  const settings = useQuery({ queryKey: ['public-settings', eventId], queryFn: () => invitationAnalyticsService.getPublicSettings(eventId) });

  const form: PublicEventSettingsRequest = draft ?? (settings.data ? {
    rsvpPolicy: settings.data.rsvpPolicy as PublicEventSettingsRequest['rsvpPolicy'],
    consentRequired: settings.data.consentRequired,
    consentVersion: settings.data.consentVersion,
  } : { rsvpPolicy: 'OPTIONAL', consentRequired: false, consentVersion: null });

  const saveMutation = useMutation({
    mutationFn: () => invitationAnalyticsService.updatePublicSettings(eventId, form),
    onSuccess: (data) => {
      queryClient.setQueryData(['public-settings', eventId], data);
      setSaved(true);
      window.setTimeout(() => setSaved(false), 2500);
    },
  });

  const loading = analytics.isLoading || rsvp.isLoading || settings.isLoading;
  const error = analytics.error || rsvp.error || settings.error || saveMutation.error;
  if (loading) return <div className="rounded-2xl border border-[var(--hg-line)] bg-[var(--hg-surface-raised)] p-8"><div className="flex items-center gap-3 text-sm text-[var(--hg-muted)]"><Loader2 className="h-4 w-4 animate-spin" aria-hidden="true" /> Chargement du suivi invitations…</div></div>;
  if (error) return <StateError error={error} title="Impossible de charger le suivi invitations" onRetry={() => { void analytics.refetch(); void rsvp.refetch(); void settings.refetch(); }} />;
  if (!analytics.data || !rsvp.data || !settings.data) return null;

  return (
    <section className="space-y-5" aria-labelledby="invitation-analytics-title">
      <div className="flex flex-col gap-1"><p className="hg-eyebrow">Pilotage événement</p><h2 id="invitation-analytics-title" className="text-lg font-semibold text-[var(--hg-ink)]">Capacité, RSVP et import</h2><p className="text-sm text-[var(--hg-muted)]">Les indicateurs sont calculés par le backend pour l’événement sélectionné.</p></div>
      <div className="grid grid-cols-2 gap-3 sm:grid-cols-3 lg:grid-cols-6">
        <Metric label="Invitations" value={analytics.data.invitationsTotal} icon={Users} />
        <Metric label="Confirmés" value={analytics.data.confirmedGuests} icon={CheckCircle2} tone="success" />
        <Metric label="En attente" value={analytics.data.rsvpPending} icon={Clock3} tone="warning" />
        <Metric label="Admis" value={analytics.data.admittedPeople} icon={ShieldCheck} tone="success" />
        <Metric label="Refus" value={analytics.data.refusedAttempts} icon={XCircle} tone={analytics.data.refusedAttempts ? 'warning' : 'default'} />
        <Metric label="Imports" value={analytics.data.importedBatches} icon={BarChart3} />
      </div>
      <div className="grid gap-5 lg:grid-cols-[1fr_1.1fr]">
        <div className="rounded-2xl border border-[var(--hg-line)] bg-[var(--hg-surface-raised)] p-5 shadow-[var(--hg-shadow-soft)]">
          <h3 className="text-sm font-semibold text-[var(--hg-ink)]">Synthèse RSVP</h3>
          <div className="mt-4 grid grid-cols-2 gap-3 text-sm"><div className="rounded-xl bg-[var(--hg-surface)] p-3"><span className="text-[var(--hg-muted)]">Acceptés</span><strong className="mt-1 block text-xl text-emerald-700">{rsvp.data.accepted}</strong></div><div className="rounded-xl bg-[var(--hg-surface)] p-3"><span className="text-[var(--hg-muted)]">Refusés</span><strong className="mt-1 block text-xl text-rose-700">{rsvp.data.declined}</strong></div><div className="rounded-xl bg-[var(--hg-surface)] p-3"><span className="text-[var(--hg-muted)]">En attente</span><strong className="mt-1 block text-xl text-amber-700">{rsvp.data.pending}</strong></div><div className="rounded-xl bg-[var(--hg-surface)] p-3"><span className="text-[var(--hg-muted)]">Quota confirmé</span><strong className="mt-1 block text-xl text-[var(--hg-ink)]">{rsvp.data.confirmedGuests}</strong></div></div>
          <p className="mt-4 text-xs text-[var(--hg-muted)]">QR unifiés actifs : {analytics.data.invitationsWithUnifiedQr}. Liens invités actifs : {analytics.data.invitationsWithGuestLink}. Quota consommé : {analytics.data.quotaConsumed}.</p>
        </div>
        <form className="rounded-2xl border border-[var(--hg-line)] bg-[var(--hg-surface-raised)] p-5 shadow-[var(--hg-shadow-soft)]" onSubmit={(event) => { event.preventDefault(); saveMutation.mutate(); }}>
          <h3 className="text-sm font-semibold text-[var(--hg-ink)]">Politique RSVP et consentement</h3>
          <p className="mt-1 text-xs leading-5 text-[var(--hg-muted)]">Ces règles s’appliquent aux réponses publiques selon la décision du backend.</p>
          <label className="mt-4 block text-xs font-semibold text-[var(--hg-ink)]" htmlFor="rsvp-policy">Politique RSVP</label>
          <select id="rsvp-policy" value={form.rsvpPolicy} onChange={(event) => setDraft((current) => ({ ...(current ?? form), rsvpPolicy: event.target.value as PublicEventSettingsRequest['rsvpPolicy'] }))} className="mt-1.5 min-h-11 w-full rounded-xl border border-[var(--hg-line)] bg-white px-3 text-sm text-[var(--hg-ink)] outline-none focus:border-[var(--hg-brand)] focus:ring-4 focus:ring-[var(--hg-brand)]/10"><option value="NOT_REQUIRED">Pas de RSVP obligatoire</option><option value="OPTIONAL">RSVP facultatif</option><option value="REQUIRED">RSVP obligatoire</option></select>
          <label className="mt-4 flex items-start gap-3 rounded-xl border border-[var(--hg-line)] bg-white p-3 text-sm text-[var(--hg-ink)]"><input type="checkbox" checked={form.consentRequired} onChange={(event) => setDraft((current) => ({ ...(current ?? form), consentRequired: event.target.checked }))} className="mt-0.5 h-4 w-4 accent-[var(--hg-brand)]" /> <span><strong className="block text-xs">Demander un consentement</strong><span className="mt-1 block text-xs text-[var(--hg-muted)]">Une version doit être renseignée pour rendre ce consentement traçable.</span></span></label>
          <label className="mt-4 block text-xs font-semibold text-[var(--hg-ink)]" htmlFor="consent-version">Version du consentement</label>
          <input id="consent-version" value={form.consentVersion ?? ''} onChange={(event) => setDraft((current) => ({ ...(current ?? form), consentVersion: event.target.value.trim() || null }))} disabled={!form.consentRequired} placeholder="ex. 2026-12-v1" className="mt-1.5 min-h-11 w-full rounded-xl border border-[var(--hg-line)] bg-white px-3 text-sm text-[var(--hg-ink)] outline-none disabled:bg-[var(--hg-surface)] focus:border-[var(--hg-brand)] focus:ring-4 focus:ring-[var(--hg-brand)]/10" />
          {saveMutation.error && <p className="mt-3 text-xs font-medium text-rose-700">La sauvegarde a été refusée. Vérifiez vos droits ou réessayez.</p>}
          <button type="submit" disabled={saveMutation.isPending || (form.consentRequired && !form.consentVersion)} className="mt-5 inline-flex min-h-11 items-center justify-center gap-2 rounded-xl bg-[var(--hg-brand)] px-4 text-xs font-semibold text-white hover:bg-[var(--hg-brand-strong)] disabled:opacity-50"><Save className="h-4 w-4" aria-hidden="true" />{saveMutation.isPending ? 'Enregistrement…' : saved ? 'Enregistré' : 'Enregistrer la politique'}</button>
        </form>
      </div>
    </section>
  );
}
