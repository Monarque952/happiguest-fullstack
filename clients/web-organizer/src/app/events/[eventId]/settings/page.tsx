"use client";

import { useCallback, useEffect, useState } from "react";
import { Alert } from "@/components/ui/alert";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { apiFetch, type EventDetails, type PublicEventSettingsView, type PublicRsvpSummary } from "@/lib/api";
import { buildEventUpdateRequest } from "@/lib/organizer-actions";
import { createRequestId } from "@/lib/utils";
import { useVisibleRefresh } from "@/lib/use-visible-refresh";

function localDateTime(value: string | null | undefined): string {
  if (!value) return "";
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return "";
  const local = new Date(date.getTime() - date.getTimezoneOffset() * 60_000);
  return local.toISOString().slice(0, 16);
}

export default function EventSettingsPage({ params }: { params: Promise<{ eventId: string }> }) {
  const [eventId, setEventId] = useState<string>();
  const [event, setEvent] = useState<EventDetails>();
  const [publicSettings, setPublicSettings] = useState<PublicEventSettingsView>();
  const [summary, setSummary] = useState<PublicRsvpSummary>();
  const [error, setError] = useState<string | null>(null);
  const [message, setMessage] = useState<string | null>(null);
  const [pending, setPending] = useState(false);

  const load = useCallback(async (id: string) => {
    setError(null);
    try {
      const context = { eventId: id, requestId: createRequestId() };
      const [eventResult, settingsResult, summaryResult] = await Promise.all([
        apiFetch<EventDetails>(`/api/v1/events/${id}`, {}, context),
        apiFetch<PublicEventSettingsView>(`/api/v1/events/${id}/public-settings`, {}, context),
        apiFetch<PublicRsvpSummary>(`/api/v1/events/${id}/rsvp-summary`, {}, context),
      ]);
      setEvent(eventResult);
      setPublicSettings(settingsResult);
      setSummary(summaryResult);
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : "Les paramètres sont indisponibles.");
    }
  }, []);

  useEffect(() => { void params.then(({ eventId: id }) => setEventId(id)); }, [params]);
  useVisibleRefresh(() => eventId ? load(eventId) : undefined, { enabled: Boolean(eventId) });

  async function changeArchiveState(action: "archive" | "restore") {
    if (!eventId) return;
    setPending(true); setError(null); setMessage(null);
    try {
      const updated = await apiFetch<EventDetails>(`/api/v1/events/${eventId}/${action}`, { method: "POST" }, { eventId, requestId: createRequestId() });
      setEvent(updated); setMessage(action === "archive" ? "Événement archivé." : "Événement restauré.");
    } catch (caught) { setError(caught instanceof Error ? caught.message : "La mise à jour de l’événement a échoué."); } finally { setPending(false); }
  }

  async function publishEvent() {
    if (!eventId) return;
    setPending(true); setError(null); setMessage(null);
    try {
      const updated = await apiFetch<EventDetails>(`/api/v1/events/${eventId}/publish`, { method: "POST" }, { eventId, requestId: createRequestId() });
      setEvent(updated); setMessage("Événement publié.");
    } catch (caught) { setError(caught instanceof Error ? caught.message : "La publication a échoué."); } finally { setPending(false); }
  }

  async function saveEvent() {
    if (!eventId || !event) return;
    setPending(true); setError(null); setMessage(null);
    try {
      const saved = await apiFetch<EventDetails>(`/api/v1/events/${eventId}`, { method: "PATCH", headers: { "Content-Type": "application/json" }, body: JSON.stringify(buildEventUpdateRequest({ name: event.name, startsAt: event.startsAt ?? "", endsAt: event.endsAt ?? "" })) }, { eventId, requestId: createRequestId() });
      setEvent(saved); setMessage("Les informations de l’événement ont été enregistrées.");
    } catch (caught) { setError(caught instanceof Error ? caught.message : "Impossible d’enregistrer l’événement."); } finally { setPending(false); }
  }

  async function savePublicSettings() {
    if (!eventId || !publicSettings) return;
    setPending(true); setError(null); setMessage(null);
    try {
      const saved = await apiFetch<PublicEventSettingsView>(`/api/v1/events/${eventId}/public-settings`, { method: "PATCH", headers: { "Content-Type": "application/json" }, body: JSON.stringify(publicSettings) }, { eventId, requestId: createRequestId() });
      setPublicSettings(saved); setMessage("Les informations publiques ont été enregistrées.");
    } catch (caught) { setError(caught instanceof Error ? caught.message : "Impossible d’enregistrer les informations publiques."); } finally { setPending(false); }
  }

  return <div className="w-full">
    <div className="mb-8"><p className="text-xs font-bold uppercase tracking-[0.2em] text-[var(--accent)]">Configuration</p><h1 className="mt-3 text-3xl font-semibold tracking-tight">Paramètres de l’événement</h1><p className="mt-2 text-sm text-[var(--muted)]">Contexte, publication invitée et actions autorisées par l’API.</p></div>
    {error && <Alert tone="danger" className="mb-6"><div className="flex flex-wrap items-center justify-between gap-3"><span>{error}</span>{eventId && <Button variant="secondary" size="sm" onClick={() => void load(eventId)}>Réessayer</Button>}</div></Alert>}
    {message && <Alert tone="success" className="mb-6">{message}</Alert>}
    {event && <section className="space-y-5 border-y border-[var(--line)] py-6"><div><p className="text-xs font-bold uppercase tracking-[0.2em] text-[var(--accent)]">Événement</p><h2 className="mt-2 text-xl font-semibold">Informations générales</h2></div><label className="block text-sm font-semibold">Nom de l’événement<Input className="mt-2" value={event.name} onChange={(inputEvent) => setEvent({ ...event, name: inputEvent.target.value })} /></label><div className="grid gap-4 sm:grid-cols-2"><label className="block text-sm font-semibold">Début<Input className="mt-2" type="datetime-local" value={localDateTime(event.startsAt)} onChange={(inputEvent) => setEvent({ ...event, startsAt: inputEvent.target.value ? new Date(inputEvent.target.value).toISOString() : null })} /></label><label className="block text-sm font-semibold">Fin<Input className="mt-2" type="datetime-local" value={localDateTime(event.endsAt)} onChange={(inputEvent) => setEvent({ ...event, endsAt: inputEvent.target.value ? new Date(inputEvent.target.value).toISOString() : null })} /></label></div><label className="block text-sm font-semibold">Statut<Input className="mt-2" value={event.status} readOnly /></label><div className="flex flex-wrap gap-3 border-t border-[var(--line)] pt-5"><Button type="button" disabled={pending} onClick={() => void saveEvent()}>{pending ? "Enregistrement…" : "Enregistrer l’événement"}</Button>{event.status === "DRAFT" && <Button variant="secondary" disabled={pending} onClick={() => void publishEvent()}>Publier l’événement</Button>}{event.status === "ARCHIVED" ? <Button variant="secondary" disabled={pending} onClick={() => void changeArchiveState("restore")}>{pending ? "Restauration…" : "Restaurer l’événement"}</Button> : <Button variant="secondary" disabled={pending} onClick={() => void changeArchiveState("archive")}>{pending ? "Archivage…" : "Archiver l’événement"}</Button>}</div></section>}
    {publicSettings && event && <form className="mt-8 space-y-4 border-y border-[var(--line)] py-6" onSubmit={(formEvent) => { formEvent.preventDefault(); void savePublicSettings(); }}>
      <div><p className="text-xs font-bold uppercase tracking-[0.2em] text-[var(--accent)]">Espace invité</p><h2 className="mt-2 text-xl font-semibold">Informations visibles par les invités</h2><p className="mt-1 text-sm text-[var(--muted)]">Préparez la page RSVP sans publier de contenu non validé.</p></div>
      <label className="block text-sm font-semibold">Titre public<Input className="mt-2" value={publicSettings.publicTitle ?? ""} onChange={(inputEvent) => setPublicSettings({ ...publicSettings, publicTitle: inputEvent.target.value })} placeholder={event.name} /></label>
      <label className="block text-sm font-semibold">Description publique<textarea className="mt-2 min-h-28 w-full rounded-md border border-[var(--line)] bg-white px-3 py-2 text-sm" value={publicSettings.publicDescription ?? ""} onChange={(inputEvent) => setPublicSettings({ ...publicSettings, publicDescription: inputEvent.target.value })} /></label>
      <label className="block text-sm font-semibold">Lieu<Input className="mt-2" value={publicSettings.venue ?? ""} onChange={(inputEvent) => setPublicSettings({ ...publicSettings, venue: inputEvent.target.value })} placeholder="Lieu de l’événement" /></label>
      <label className="block text-sm font-semibold">Informations pratiques<textarea className="mt-2 min-h-28 w-full rounded-md border border-[var(--line)] bg-white px-3 py-2 text-sm" value={publicSettings.practicalInformation ?? ""} onChange={(inputEvent) => setPublicSettings({ ...publicSettings, practicalInformation: inputEvent.target.value })} placeholder="Accès, stationnement, consignes…" /></label>
      <div className="grid gap-4 sm:grid-cols-2"><label className="block text-sm font-semibold">Date limite RSVP<Input className="mt-2" type="datetime-local" value={localDateTime(publicSettings.rsvpDeadline)} onChange={(inputEvent) => setPublicSettings({ ...publicSettings, rsvpDeadline: inputEvent.target.value ? new Date(inputEvent.target.value).toISOString() : null })} /></label><label className="block text-sm font-semibold">Politique RSVP<select className="mt-2 h-10 w-full rounded-md border border-[var(--line)] bg-white px-3 text-sm font-normal" value={publicSettings.rsvpPolicy} onChange={(inputEvent) => setPublicSettings({ ...publicSettings, rsvpPolicy: inputEvent.target.value })}><option value="OPTIONAL">Réponse facultative</option><option value="REQUIRED">Réponse obligatoire</option><option value="RSVP_NOT_REQUIRED">Aucune réponse demandée</option></select></label></div>
      <label className="flex items-center gap-3 text-sm"><input type="checkbox" checked={publicSettings.consentRequired} onChange={(inputEvent) => setPublicSettings({ ...publicSettings, consentRequired: inputEvent.target.checked })} /> Demander le consentement avant la réponse</label>
      {publicSettings.consentRequired && <label className="block text-sm font-semibold">Version du consentement<Input className="mt-2" value={publicSettings.consentVersion ?? ""} onChange={(inputEvent) => setPublicSettings({ ...publicSettings, consentVersion: inputEvent.target.value })} placeholder="ex. v1-2026-12" /></label>}
      <label className="flex items-center gap-3 text-sm"><input type="checkbox" checked={publicSettings.dietaryPreferencesEnabled} onChange={(inputEvent) => setPublicSettings({ ...publicSettings, dietaryPreferencesEnabled: inputEvent.target.checked })} /> Préférences alimentaires</label><label className="flex items-center gap-3 text-sm"><input type="checkbox" checked={publicSettings.accessibilityPreferencesEnabled} onChange={(inputEvent) => setPublicSettings({ ...publicSettings, accessibilityPreferencesEnabled: inputEvent.target.checked })} /> Besoins d’accessibilité</label>
      <div className="flex flex-wrap items-center justify-between gap-3"><Button type="submit" disabled={pending}>{pending ? "Enregistrement…" : "Enregistrer les informations publiques"}</Button>{summary && <p className="text-sm text-[var(--muted)]">RSVP : {summary.accepted} acceptée(s) · {summary.declined} refusée(s) · {summary.pending} en attente</p>}</div>
    </form>}
  </div>;
}
