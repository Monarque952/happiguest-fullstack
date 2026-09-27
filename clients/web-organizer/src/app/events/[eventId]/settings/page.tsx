"use client";

import { useEffect, useState } from "react";
import { Alert } from "@/components/ui/alert";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { apiFetch, type EventDetails } from "@/lib/api";
import { createRequestId } from "@/lib/utils";

export default function EventSettingsPage({ params }: { params: Promise<{ eventId: string }> }) {
  const [eventId, setEventId] = useState<string>(); const [event, setEvent] = useState<EventDetails>(); const [error, setError] = useState<string | null>(null);
  async function load(id: string) { setError(null); try { setEvent(await apiFetch<EventDetails>(`/api/v1/events/${id}`, {}, { eventId: id, requestId: createRequestId() })); } catch (e) { setError(e instanceof Error ? e.message : "Les paramètres sont indisponibles."); } }
  useEffect(() => { void params.then(({ eventId: id }) => { setEventId(id); void load(id); }); }, [params]);
  return <div className="mx-auto max-w-2xl"><div className="mb-8"><p className="text-xs font-bold uppercase tracking-[0.2em] text-[var(--accent)]">Configuration</p><h1 className="mt-3 text-3xl font-semibold tracking-tight">Paramètres de l’événement</h1><p className="mt-2 text-sm text-[var(--muted)]">Lecture du contexte et de son état courant.</p></div>{error && <Alert tone="danger" className="mb-6"><div className="flex flex-wrap items-center justify-between gap-3"><span>{error}</span>{eventId && <Button variant="secondary" size="sm" onClick={() => void load(eventId)}>Réessayer</Button>}</div></Alert>}{event && <div className="space-y-5 border-y border-[var(--line)] py-6"><label className="block text-sm font-semibold">Nom de l’événement<Input className="mt-2" value={event.name} readOnly /></label><label className="block text-sm font-semibold">Statut<Input className="mt-2" value={event.status} readOnly /></label><p className="border-t border-[var(--line)] pt-5 text-sm text-[var(--muted)]">Les changements sensibles restent soumis aux permissions et aux endpoints d’administration du backend.</p></div>}</div>;
}
