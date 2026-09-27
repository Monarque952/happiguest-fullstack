"use client";

import { useEffect, useState } from "react";
import { Alert } from "@/components/ui/alert";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { apiFetch, type EventMembership } from "@/lib/api";
import { createRequestId } from "@/lib/utils";

export default function TeamPage({ params }: { params: Promise<{ eventId: string }> }) {
  const [eventId, setEventId] = useState<string>(); const [members, setMembers] = useState<EventMembership[]>([]); const [error, setError] = useState<string | null>(null);
  async function load(id: string) { setError(null); try { setMembers(await apiFetch<EventMembership[]>(`/api/v1/events/${id}/memberships`, {}, { eventId: id, requestId: createRequestId() })); } catch (e) { setError(e instanceof Error ? e.message : "L’équipe est indisponible."); } }
  useEffect(() => { void params.then(({ eventId: id }) => { setEventId(id); void load(id); }); }, [params]);
  return <div><div className="mb-8"><p className="text-xs font-bold uppercase tracking-[0.2em] text-[var(--accent)]">Collaboration</p><h1 className="mt-3 text-3xl font-semibold tracking-tight">Équipe événementielle</h1><p className="mt-2 text-sm text-[var(--muted)]">Les membres et leurs autorisations sont pilotés par l’API.</p></div>{error && <Alert tone="danger" className="mb-6"><div className="flex flex-wrap items-center justify-between gap-3"><span>{error}</span>{eventId && <Button variant="secondary" size="sm" onClick={() => void load(eventId)}>Réessayer</Button>}</div></Alert>}<div className="divide-y divide-[var(--line)] border-y border-[var(--line)]">{members.length === 0 && !error ? <p className="px-2 py-12 text-sm text-[var(--muted)]">Aucun membre n’est visible pour cet événement.</p> : members.map((member) => <div key={member.id} className="flex flex-wrap items-center justify-between gap-4 px-2 py-5"><div><p className="font-semibold">Membership {member.id.slice(0, 8)}…</p><p className="mt-1 text-sm text-[var(--muted)]">{member.role}</p></div><Badge className={member.status === "ACTIVE" ? "bg-green-100 text-green-800" : "bg-slate-100 text-slate-600"}>{member.status}</Badge></div>)}</div></div>;
}
