"use client";

import { useRouter } from "next/navigation";
import { FormEvent, useEffect, useState } from "react";
import { Alert } from "@/components/ui/alert";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { getEventMemberships } from "@/lib/session";
import { apiFetch, type EventMembership } from "@/lib/api";
import { buildEventRequest } from "@/lib/organizer-actions";
import { createRequestId } from "@/lib/utils";

export default function NewEventPage() {
  const router = useRouter();
  const [memberships, setMemberships] = useState<EventMembership[]>([]);
  const [organizationId, setOrganizationId] = useState("");
  const [name, setName] = useState("");
  const [startsAt, setStartsAt] = useState("");
  const [endsAt, setEndsAt] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [pending, setPending] = useState(false);

  useEffect(() => { void getEventMemberships().then((items) => { setMemberships(items); if (!organizationId && items[0]) setOrganizationId(items[0].organizationId); }).catch((caught) => setError(caught instanceof Error ? caught.message : "Impossible de charger vos organisations.")); }, [organizationId]);

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault(); setPending(true); setError(null);
    try {
      if (!organizationId) throw new Error("Aucune organisation autorisée n’est disponible.");
      const created = await apiFetch<{ id: string }>(`/api/v1/organizations/${organizationId}/events`, { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify(buildEventRequest(name, startsAt, endsAt)) }, { requestId: createRequestId() });
      router.replace(`/events/${created.id}`);
    } catch (caught) { setError(caught instanceof Error ? caught.message : "La création de l’événement a échoué."); } finally { setPending(false); }
  }

  return <main className="mx-auto max-w-2xl"><div className="mb-8"><p className="text-xs font-bold uppercase tracking-[0.2em] text-[var(--accent)]">Configuration</p><h1 className="mt-3 text-3xl font-semibold tracking-tight">Créer un événement</h1><p className="mt-2 text-sm text-[var(--muted)]">Les données pourront être complétées depuis les paramètres de l’événement.</p></div>{error && <Alert tone="danger" className="mb-6">{error}</Alert>}<form className="space-y-5 border-y border-[var(--line)] py-6" onSubmit={submit}><label className="block text-sm font-semibold">Organisation<select className="mt-2 h-10 w-full rounded-md border border-[var(--line)] bg-white px-3 text-sm" value={organizationId} onChange={(event) => setOrganizationId(event.target.value)} required><option value="">Sélectionner</option>{Array.from(new Map(memberships.map((item) => [item.organizationId, item.organizationId])).entries()).map(([id]) => <option key={id} value={id}>{id}</option>)}</select></label><label className="block text-sm font-semibold">Nom de l’événement<Input className="mt-2" value={name} onChange={(event) => setName(event.target.value)} required /></label><div className="grid gap-5 sm:grid-cols-2"><label className="block text-sm font-semibold">Date de début<Input className="mt-2" type="date" value={startsAt} onChange={(event) => setStartsAt(event.target.value)} /></label><label className="block text-sm font-semibold">Date de fin<Input className="mt-2" type="date" value={endsAt} onChange={(event) => setEndsAt(event.target.value)} /></label></div><div className="flex flex-wrap gap-3"><Button type="submit" disabled={pending}>{pending ? "Création…" : "Créer l’événement"}</Button><Button type="button" variant="secondary" onClick={() => router.back()}>Annuler</Button></div></form></main>;
}
