"use client";

import { useCallback, useEffect, useState } from "react";
import { Alert } from "@/components/ui/alert";
import { Button } from "@/components/ui/button";
import { ConfirmDialog } from "@/components/ui/confirm-dialog";
import { Input } from "@/components/ui/input";
import { apiFetch, type EventDetails, type EventSession, type Venue } from "@/lib/api";
import { createRequestId } from "@/lib/utils";
import { useVisibleRefresh } from "@/lib/use-visible-refresh";

function toIso(value: string): string { return new Date(value).toISOString(); }

function toLocalInput(value: string): string {
  const date = new Date(value);
  const offset = date.getTimezoneOffset() * 60_000;
  return new Date(date.getTime() - offset).toISOString().slice(0, 16);
}

export default function PlanningPage({ params }: { params: Promise<{ eventId: string }> }) {
  const [eventId, setEventId] = useState("");
  const [organizationId, setOrganizationId] = useState("");
  const [venues, setVenues] = useState<Venue[]>([]);
  const [sessions, setSessions] = useState<EventSession[]>([]);
  const [venueName, setVenueName] = useState("");
  const [venueCity, setVenueCity] = useState("");
  const [editingVenue, setEditingVenue] = useState<Venue | null>(null);
  const [sessionName, setSessionName] = useState("");
  const [sessionVenue, setSessionVenue] = useState("");
  const [sessionStart, setSessionStart] = useState("");
  const [sessionEnd, setSessionEnd] = useState("");
  const [editingSession, setEditingSession] = useState<EventSession | null>(null);
  const [venueToDelete, setVenueToDelete] = useState<Venue | null>(null);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);

  const load = useCallback(async (id: string) => {
    setError(null);
    try {
      const context = { eventId: id, requestId: createRequestId() };
      const event = await apiFetch<EventDetails>(`/api/v1/events/${id}`, {}, context);
      const [venueList, sessionList] = await Promise.all([
        apiFetch<Venue[]>(`/api/v1/organizations/${event.organizationId}/venues`, {}, context),
        apiFetch<EventSession[]>(`/api/v1/events/${id}/sessions`, {}, context),
      ]);
      setOrganizationId(event.organizationId);
      setVenues(venueList);
      setSessions(sessionList);
    } catch (caught) { setError(caught instanceof Error ? caught.message : "Le planning est indisponible."); }
  }, []);

  useEffect(() => { void params.then(({ eventId: id }) => { setEventId(id); void load(id); }); }, [load, params]);
  useVisibleRefresh(() => eventId ? load(eventId) : undefined, { enabled: Boolean(eventId) });

  function resetVenueForm() { setVenueName(""); setVenueCity(""); setEditingVenue(null); }
  function startVenueEdit(venue: Venue) { setEditingVenue(venue); setVenueName(venue.name); setVenueCity(venue.city ?? ""); }

  async function saveVenue(event: React.FormEvent) {
    event.preventDefault();
    if (!organizationId || !venueName.trim()) return;
    setBusy(true); setError(null); setNotice(null);
    try {
      const body = { name: venueName, city: venueCity, country: editingVenue?.country ?? "CD", addressLine: editingVenue?.addressLine ?? null, notes: editingVenue?.notes ?? null };
      const path = `/api/v1/organizations/${organizationId}/venues`;
      const venue = editingVenue
        ? await apiFetch<Venue>(`${path}/${editingVenue.id}`, { method: "PATCH", headers: { "Content-Type": "application/json" }, body: JSON.stringify(body) }, { eventId, requestId: createRequestId() })
        : await apiFetch<Venue>(path, { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify(body) }, { eventId, requestId: createRequestId() });
      setVenues((current) => editingVenue ? current.map((item) => item.id === venue.id ? venue : item) : [...current, venue]);
      resetVenueForm(); setNotice(editingVenue ? "Le lieu a été modifié." : "Le lieu a été ajouté.");
    } catch (caught) { setError(caught instanceof Error ? caught.message : "Impossible d’enregistrer le lieu."); }
    finally { setBusy(false); }
  }

  async function deleteVenue(venue: Venue) {
    if (!organizationId) return;
    setBusy(true); setError(null); setNotice(null);
    try {
      await apiFetch(`/api/v1/organizations/${organizationId}/venues/${venue.id}`, { method: "DELETE" }, { eventId, requestId: createRequestId() });
      setVenues((current) => current.filter((item) => item.id !== venue.id));
      setVenueToDelete(null); if (editingVenue?.id === venue.id) resetVenueForm();
      setNotice("Le lieu a été supprimé.");
    } catch (caught) { setError(caught instanceof Error ? caught.message : "Impossible de supprimer le lieu. Vérifiez qu’il n’est plus utilisé par une session."); }
    finally { setBusy(false); }
  }

  function resetSessionForm() { setSessionName(""); setSessionVenue(""); setSessionStart(""); setSessionEnd(""); setEditingSession(null); }
  function startSessionEdit(session: EventSession) {
    setEditingSession(session); setSessionName(session.name); setSessionVenue(session.venueId ?? "");
    setSessionStart(toLocalInput(session.startsAt)); setSessionEnd(toLocalInput(session.endsAt));
  }

  async function saveSession(event: React.FormEvent) {
    event.preventDefault();
    if (!eventId || !sessionName.trim() || !sessionStart || !sessionEnd) return;
    setBusy(true); setError(null); setNotice(null);
    try {
      const body = { venueId: sessionVenue || null, name: sessionName, startsAt: toIso(sessionStart), endsAt: toIso(sessionEnd) };
      const path = `/api/v1/events/${eventId}/sessions`;
      const session = editingSession
        ? await apiFetch<EventSession>(`${path}/${editingSession.id}`, { method: "PATCH", headers: { "Content-Type": "application/json" }, body: JSON.stringify(body) }, { eventId, requestId: createRequestId() })
        : await apiFetch<EventSession>(path, { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify(body) }, { eventId, requestId: createRequestId() });
      setSessions((current) => {
        const next = editingSession ? current.map((item) => item.id === session.id ? session : item) : [...current, session];
        return next.sort((left, right) => left.startsAt.localeCompare(right.startsAt));
      });
      resetSessionForm(); setNotice(editingSession ? "La session a été modifiée." : "La session a été ajoutée.");
    } catch (caught) { setError(caught instanceof Error ? caught.message : "Impossible d’enregistrer la session."); }
    finally { setBusy(false); }
  }

  async function changeSession(session: EventSession) {
    setBusy(true); setError(null); setNotice(null);
    try {
      const action = session.status === "CANCELLED" ? "restore" : "cancel";
      const updated = await apiFetch<EventSession>(`/api/v1/events/${eventId}/sessions/${session.id}/${action}`, { method: "POST" }, { eventId, requestId: createRequestId() });
      setSessions((current) => current.map((item) => item.id === updated.id ? updated : item));
      setNotice(action === "cancel" ? "La session a été annulée." : "La session a été restaurée.");
    } catch (caught) { setError(caught instanceof Error ? caught.message : "Impossible de modifier la session."); }
    finally { setBusy(false); }
  }

  return <div className="w-full">
    <div className="mb-8"><p className="text-xs font-bold uppercase tracking-[0.2em] text-[var(--accent)]">Organisation</p><h1 className="mt-3 text-3xl font-semibold tracking-tight">Planning de l’événement</h1><p className="mt-2 text-sm text-[var(--muted)]">Centralisez les lieux réutilisables et les sessions de votre événement.</p></div>
    {error && <Alert tone="danger" className="mb-6">{error}</Alert>}
    {notice && <Alert tone="success" className="mb-6">{notice}</Alert>}
    <section className="mb-10 border-y border-[var(--line)] py-6">
      <div className="mb-5"><h2 className="text-lg font-semibold">Lieux</h2><p className="mt-1 text-sm text-[var(--muted)]">Les lieux appartiennent à votre organisation et peuvent être réutilisés.</p></div>
      <form className="grid gap-3 md:grid-cols-[minmax(0,1fr)_minmax(0,1fr)_auto_auto]" onSubmit={(event) => void saveVenue(event)}>
        <Input value={venueName} onChange={(event) => setVenueName(event.target.value)} placeholder="Nom du lieu" aria-label="Nom du lieu" required />
        <Input value={venueCity} onChange={(event) => setVenueCity(event.target.value)} placeholder="Ville" aria-label="Ville" />
        <Button type="submit" disabled={busy || !venueName.trim()}>{editingVenue ? "Enregistrer" : "Ajouter le lieu"}</Button>
        {editingVenue && <Button type="button" variant="secondary" disabled={busy} onClick={resetVenueForm}>Annuler</Button>}
      </form>
      <div className="mt-5 divide-y divide-[var(--line)] border-y border-[var(--line)]">{venues.length === 0 ? <p className="px-2 py-6 text-sm text-[var(--muted)]">Aucun lieu enregistré.</p> : venues.map((venue) => <div key={venue.id} className="flex flex-wrap items-center justify-between gap-3 px-2 py-4"><div><p className="font-semibold">{venue.name}</p><p className="text-sm text-[var(--muted)]">{venue.city || "Ville non précisée"}</p></div><div className="flex gap-2"><Button variant="ghost" size="sm" disabled={busy} onClick={() => startVenueEdit(venue)}>Modifier</Button><Button variant="ghost" size="sm" disabled={busy} onClick={() => setVenueToDelete(venue)}>Supprimer</Button></div></div>)}</div>
    </section>
    <section className="border-y border-[var(--line)] py-6">
      <div className="mb-5"><h2 className="text-lg font-semibold">Sessions</h2><p className="mt-1 text-sm text-[var(--muted)]">Les heures sont envoyées au serveur en UTC et restent rattachées à cet événement.</p></div>
      <form className="grid gap-3 lg:grid-cols-[minmax(0,1fr)_minmax(0,1fr)_minmax(0,1fr)_minmax(0,1fr)_auto_auto]" onSubmit={(event) => void saveSession(event)}>
        <Input value={sessionName} onChange={(event) => setSessionName(event.target.value)} placeholder="Nom de la session" aria-label="Nom de la session" required />
        <select className="h-10 rounded-md border border-[var(--line)] bg-white px-3 text-sm" value={sessionVenue} onChange={(event) => setSessionVenue(event.target.value)} aria-label="Lieu de la session"><option value="">Sans lieu</option>{venues.map((venue) => <option key={venue.id} value={venue.id}>{venue.name}</option>)}</select>
        <Input type="datetime-local" value={sessionStart} onChange={(event) => setSessionStart(event.target.value)} aria-label="Début de la session" required />
        <Input type="datetime-local" value={sessionEnd} onChange={(event) => setSessionEnd(event.target.value)} aria-label="Fin de la session" required />
        <Button type="submit" disabled={busy || !sessionName.trim() || !sessionStart || !sessionEnd}>{editingSession ? "Enregistrer" : "Ajouter"}</Button>
        {editingSession && <Button type="button" variant="secondary" disabled={busy} onClick={resetSessionForm}>Annuler</Button>}
      </form>
      <div className="mt-5 divide-y divide-[var(--line)] border-y border-[var(--line)]">{sessions.length === 0 ? <p className="px-2 py-6 text-sm text-[var(--muted)]">Aucune session planifiée.</p> : sessions.map((session) => <div key={session.id} className="flex flex-wrap items-center justify-between gap-4 px-2 py-4"><div><p className="font-semibold">{session.name}</p><p className="mt-1 text-sm text-[var(--muted)]">{new Date(session.startsAt).toLocaleString()} → {new Date(session.endsAt).toLocaleTimeString()} {session.venueId ? `· ${venues.find((venue) => venue.id === session.venueId)?.name ?? "Lieu"}` : ""}</p></div><div className="flex flex-wrap gap-2"><Button variant="ghost" size="sm" disabled={busy} onClick={() => startSessionEdit(session)}>Modifier</Button><Button variant="secondary" size="sm" disabled={busy} onClick={() => void changeSession(session)}>{session.status === "CANCELLED" ? "Restaurer" : "Annuler"}</Button></div></div>)}</div>
    </section>
    <ConfirmDialog open={venueToDelete !== null} title="Supprimer ce lieu ?" description="Le lieu ne pourra être supprimé que s’il n’est plus utilisé par une session." confirmLabel="Supprimer" busy={busy} onCancel={() => setVenueToDelete(null)} onConfirm={() => { if (venueToDelete) void deleteVenue(venueToDelete); }} />
  </div>;
}
