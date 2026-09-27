"use client";

import { useEffect, useState } from "react";
import { Alert } from "@/components/ui/alert";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { apiFetch } from "@/lib/api";
import { createRequestId } from "@/lib/utils";

interface EventTable { id: string; name: string; capacity?: number | null; invitationCount: number; assignedGuestsCount: number; }

export default function TablesPage({ params }: { params: Promise<{ eventId: string }> }) {
  const [eventId, setEventId] = useState<string>(); const [tables, setTables] = useState<EventTable[]>([]); const [error, setError] = useState<string | null>(null);
  async function load(id: string) { setError(null); try { setTables(await apiFetch<EventTable[]>("/api/v1/tables", {}, { eventId: id, requestId: createRequestId() })); } catch (e) { setError(e instanceof Error ? e.message : "Les tables sont indisponibles."); } }
  useEffect(() => { void params.then(({ eventId: id }) => { setEventId(id); void load(id); }); }, [params]);
  return <div><div className="mb-8"><p className="text-xs font-bold uppercase tracking-[0.2em] text-[var(--accent)]">Organisation</p><h1 className="mt-3 text-3xl font-semibold tracking-tight">Tables</h1><p className="mt-2 text-sm text-[var(--muted)]">Suivez les affectations sans perdre la capacité prévue.</p></div>{error && <Alert tone="danger" className="mb-6"><div className="flex flex-wrap items-center justify-between gap-3"><span>{error}</span>{eventId && <Button variant="secondary" size="sm" onClick={() => void load(eventId)}>Réessayer</Button>}</div></Alert>}<div className="divide-y divide-[var(--line)] border-y border-[var(--line)]">{tables.length === 0 && !error ? <p className="px-2 py-12 text-sm text-[var(--muted)]">Aucune table n’est encore configurée.</p> : tables.map((table) => <div key={table.id} className="flex flex-wrap items-center justify-between gap-4 px-2 py-5"><div><p className="font-semibold">{table.name}</p><p className="mt-1 text-sm text-[var(--muted)]">{table.invitationCount} invitation(s) affectée(s)</p></div><div className="flex items-center gap-3"><Badge>{table.assignedGuestsCount} places affectées</Badge>{table.capacity != null && <span className="text-sm text-[var(--muted)]">capacité {table.capacity}</span>}</div></div>)}</div></div>;
}
