"use client";

import { useCallback, useEffect, useState } from "react";
import { Alert } from "@/components/ui/alert";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { apiFetch, type EventDetails, type EventSession, type Venue } from "@/lib/api";
import { createRequestId } from "@/lib/utils";
import { useVisibleRefresh } from "@/lib/use-visible-refresh";

function toIso(value: string): string {
  return new Date(value).toISOString();
}

export default function PlanningPage({ params }: { params: Promise<{ eventId: string }> }) {
  const [eventId, setEventId] = useState("");
  const [organizationId, setOrganizationId] = useState("");
  const [venues, setVenues] = useState<Venue[]>([]);
  const [sessions, setSessions] = useState<EventSession[]>([]);
  const [venueName, setVenueName] = useState("");
  const [venueCity, setVenueCity] = useState("");
  const [sessionName, setSessionName] = useState("");
  const [sessionVenue, setSessionVenue] = useState("");
  const [sessionStart, setSessionStart] = useState("");
  const [sessionEnd, setSessionEnd] = useState("");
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
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : "Le planning est indisponible.");
    }
  }, []);

  useEffect(() => { void params.then(({ eventId: id }) => { setEventId(id); void load(id); }); }, [load, params]);
  useVisibleRefresh(() => eventId ? load(eventId) : undefined, { enabled: Boolean(eventId) });

  async function createVenue(event: React.FormEvent) {
    event.preventDefault();
    if (!organizationId || !venueName.trim()) return;
    setBusy(true); setError(null); setNotice(null);
    try {
      const venue = await apiFetch<Venue>(`/api/v1/organizations/${organizationId}/venues`, { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify({ name: venueName, city: venueCity, country: "CD" }) }, { eventId, requestId: createRequestId() });
      setVenues((current) => [...current, venue]); setVenueName(""); setVenueCity(""); setNotice("Le lieu a été ajouté.");
    } catch (caught) { setError(caught instanceof Error ? caught.message : "Impossible d’ajouter le lieu."); } finally { setBusy(false); }
  }

  async function createSession(event: React.FormEvent) {
    event.preventDefault();
    if (!eventId || !sessionName.trim() || !sessionStart || !sessionEnd) return;
    setBusy(true); setError(null); setNotice(null);
    try {
      const session = await apiFetch<EventSession>(`/api/v1/events/${eventId}/sessions`, { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify({ name: sessionName, venueId: sessionVenue || null, startsAt: toIso(sessionStart), endsAt: toIso(sessionEnd) }) }, { eventId, requestId: createRequestId() });
      setSessions((current) => [...current, session].sort((left, right) => left.startsAt.localeCompare(right.startsAt))); setSessionName(""); setNotice("La session a été ajoutée.");
    } catch (caught) { setError(caught instanceof Error ? caught.message : "Impossible d’ajouter la session."); } finally { setBusy(false); }
  }

  async function changeSession(session: EventSession) {
    setBusy(true); setError(null); setNotice(null);
    try {
      const action = session.status === "CANCELLED" ? "restore" : "cancel";
      const updated = await apiFetch<EventSession>(`/api/v1/events/${eventId}/sessions/${session.id}/${action}`, { method: "POST" }, { eventId, requestId: createRequestId() });
      setSessions((current) => current.map((item) => item.id === updated.id ? updated : item)); setNotice(action === "cancel" ? "La session a été annulée." : "La session a été restaurée.");
    } catch (caught) { setError(caught instanceof Error ? caught.message : "Impossible de modifier la session."); } finally { setBusy(false); }
  }

  return <div className="w-full">
    <div className="mb-8"><p className="text-xs font-bold uppercase tracking-[0.2em] text-[var(--accent)]">Organisation</p><h1 className="mt-3 text-3xl font-semibold tracking-tight">Planning de l’événement</h1><p className="mt-2 text-sm text-[var(--muted)]">Centralisez les lieux réutilisables et les sessions de votre événement.</p></div>
    {error && <Alert tone="danger" className="mb-6">{error}</Alert>}
    {notice && <Alert tone="success" className="mb-6">{notice}</Alert>}
    <section className="mb-10 border-y border-[var(--line)] py-6"><div className="mb-5"><h2 className="text-lg font-semibold">Lieux</h2><p className="mt-1 text-sm text-[var(--muted)]">Les lieux appartiennent à votre organisation et peuvent être réutilisés.</p></div><form className="grid gap-3 md:grid-cols-[minmax(0,1fr)_minmax(0,1fr)_auto]" onSubmit={(event) => void createVenue(event)}><Input value={venueName} onChange={(event) => setVenueName(event.target.value)} placeholder="Nom du lieu" aria-label="Nom du lieu" required /><Input value={venueCity} onChange={(event) => setVenueCity(event.target.value)} placeholder="Ville" aria-label="Ville" /><Button type="submit" disabled={busy || !venueName.trim()}>Ajouter le lieu</Button></form><div className="mt-5 divide-y divide-[var(--line)] border-y border-[var(--line)]">{venues.length === 0 ? <p className="px-2 py-6 text-sm text-[var(--muted)]">Aucun lieu enregistré.</p> : venues.map((venue) => <div key={venue.id} className="flex flex-wrap justify-between gap-2 px-2 py-4"><span className="font-semibold">{venue.name}</span><span className="text-sm text-[var(--muted)]">{venue.city || "Ville non précisée"}</span></div>)}</div></section>
    <section className="border-y border-[var(--line)] py-6"><div className="mb-5"><h2 className="text-lg font-semibold">Sessions</h2><p className="mt-1 text-sm text-[var(--muted)]">Les heures sont envoyées au serveur en UTC et restent rattachées à cet événement.</p></div><form className="grid gap-3 lg:grid-cols-[minmax(0,1fr)_minmax(0,1fr)_minmax(0,1fr)_minmax(0,1fr)_auto]" onSubmit={(event) => void createSession(event)}><Input value={sessionName} onChange={(event) => setSessionName(event.target.value)} placeholder="Nom de la session" aria-label="Nom de la session" required /><select className="h-10 rounded-md border border-[var(--line)] bg-white px-3 text-sm" value={sessionVenue} onChange={(event) => setSessionVenue(event.target.value)} aria-label="Lieu de la session"><option value="">Sans lieu</option>{venues.map((venue) => <option key={venue.id} value={venue.id}>{venue.name}</option>)}</select><Input type="datetime-local" value={sessionStart} onChange={(event) => setSessionStart(event.target.value)} aria-label="Début de la session" required /><Input type="datetime-local" value={sessionEnd} onChange={(event) => setSessionEnd(event.target.value)} aria-label="Fin de la session" required /><Button type="submit" disabled={busy || !sessionName.trim() || !sessionStart || !sessionEnd}>Ajouter</Button></form><div className="mt-5 divide-y divide-[var(--line)] border-y border-[var(--line)]">{sessions.length === 0 ? <p className="px-2 py-6 text-sm text-[var(--muted)]">Aucune session planifiée.</p> : sessions.map((session) => <div key={session.id} className="flex flex-wrap items-center justify-between gap-4 px-2 py-4"><div><p className="font-semibold">{session.name}</p><p className="mt-1 text-sm text-[var(--muted)]">{new Date(session.startsAt).toLocaleString()} → {new Date(session.endsAt).toLocaleTimeString()} {session.venueId ? `· ${venues.find((venue) => venue.id === session.venueId)?.name ?? "Lieu"}` : ""}</p></div><Button variant="secondary" size="sm" disabled={busy} onClick={() => void changeSession(session)}>{session.status === "CANCELLED" ? "Restaurer" : "Annuler"}</Button></div>)}</div></section>
  </div>;
}
