"use client";

import Link from "next/link";
import { CalendarDays, RefreshCw } from "lucide-react";
import { useCallback, useState } from "react";
import { Alert } from "@/components/ui/alert";
import { Button } from "@/components/ui/button";
import { Skeleton } from "@/components/ui/skeleton";
import { getEventMemberships } from "@/lib/session";
import type { EventMembership } from "@/lib/api";
import { getOperationalEventMemberships, groupEventMemberships, organizationLabel } from "@/lib/event-groups";
import { OrganizerAccountShell } from "@/components/organizer-shell";
import { useVisibleRefresh } from "@/lib/use-visible-refresh";

export default function EventsPage() {
  const [events, setEvents] = useState<EventMembership[]>([]); const [error, setError] = useState<string | null>(null); const [loading, setLoading] = useState(true);
  const load = useCallback(async () => { setLoading(true); setError(null); try { setEvents(await getEventMemberships()); } catch (e) { setError(e instanceof Error ? e.message : "Impossible de charger vos événements."); } finally { setLoading(false); } }, []);
  useVisibleRefresh(load);
  if (loading) return <OrganizerAccountShell><div className="w-full space-y-5"><Skeleton className="h-8 w-56" /><Skeleton className="h-20 w-full" /><Skeleton className="h-20 w-full" /></div></OrganizerAccountShell>;
  const operationalEvents = getOperationalEventMemberships(events);
  const groups = groupEventMemberships(operationalEvents);
  return <OrganizerAccountShell><div className="w-full"><div className="mb-10 flex items-end justify-between gap-4"><div><p className="text-xs font-bold uppercase tracking-[0.2em] text-[var(--accent)]">HappiGuest</p><h1 className="mt-3 text-3xl font-semibold tracking-tight">Vos événements</h1><p className="mt-2 text-sm text-[var(--muted)]">Choisissez l’événement que vous souhaitez préparer ou suivre.</p></div><div className="flex gap-2"><Link href="/events/new" className="text-sm font-semibold text-[var(--brand)]">Créer un événement</Link><Link href="/commerce" className="text-sm font-semibold text-[var(--brand)]">Commandes</Link><Button variant="ghost" size="sm" onClick={() => void load()}><RefreshCw size={15} /> Actualiser</Button></div></div>{error && <Alert tone="danger" className="mb-7"><div className="flex flex-wrap items-center justify-between gap-3"><span>{error}</span><Button variant="secondary" size="sm" onClick={() => void load()}>Réessayer</Button></div></Alert>}{operationalEvents.length === 0 && !error ? <div className="grid min-h-[calc(100dvh-17rem)] place-content-center border-y border-[var(--line)] px-4 py-16 text-center"><CalendarDays className="mx-auto text-[var(--brand)]" /><h2 className="mt-5 font-semibold">Aucun événement disponible</h2><p className="mx-auto mt-3 max-w-md text-sm leading-6 text-[var(--muted)]">Votre compte n’est encore associé à aucun événement actif.</p></div> : <div className="space-y-8">{groups.map((group) => <section key={group.organizationId ?? "missing"} aria-labelledby={`organization-${group.organizationId ?? "missing"}`}><h2 id={`organization-${group.organizationId ?? "missing"}`} className="mb-3 text-xs font-bold uppercase tracking-[0.16em] text-[var(--muted)]">{group.memberships[0]?.organizationName ?? organizationLabel(group)}</h2><div className="divide-y divide-[var(--line)] border-y border-[var(--line)]">{group.memberships.map((event) => <Link key={event.eventId} href={`/events/${event.eventId}`} className="flex flex-wrap items-center justify-between gap-4 px-1 py-6 transition-colors hover:bg-[var(--hg-brand-soft)]"><div><p className="font-semibold">{event.eventName}</p><p className="mt-1 text-sm text-[var(--muted)]">{event.role} · {event.status}</p></div><span className="text-sm font-semibold text-[var(--brand)]">Ouvrir →</span></Link>)}</div></section>)}</div>}</div></OrganizerAccountShell>;
}
