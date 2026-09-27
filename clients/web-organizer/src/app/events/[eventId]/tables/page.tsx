"use client";

import { useEffect, useState } from "react";
import { Alert } from "@/components/ui/alert";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { apiFetch } from "@/lib/api";
import { createRequestId } from "@/lib/utils";
import { buildTableRequest } from "@/lib/organizer-actions";

interface EventTable { id: string; name: string; capacity?: number | null; notes?: string | null; invitationCount: number; assignedGuestsCount: number; }

export default function TablesPage({ params }: { params: Promise<{ eventId: string }> }) {
  const [eventId, setEventId] = useState<string>();
  const [tables, setTables] = useState<EventTable[]>([]);
  const [name, setName] = useState("");
  const [capacity, setCapacity] = useState("");
  const [editing, setEditing] = useState<string | null>(null);
  const [editName, setEditName] = useState("");
  const [editCapacity, setEditCapacity] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  async function load(id: string) {
    setError(null);
    try {
      setTables(await apiFetch<EventTable[]>("/api/v1/tables", {}, { eventId: id, requestId: createRequestId() }));
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : "Les tables sont indisponibles.");
    }
  }

  async function createTable() {
    if (!eventId || !name.trim()) return;
    setBusy(true);
    setError(null);
    setNotice(null);
    try {
      const table = await apiFetch<EventTable>("/api/v1/tables", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(buildTableRequest(name, capacity)),
      }, { eventId, requestId: createRequestId() });
      setTables((current) => [...current, table]);
      setName("");
      setCapacity("");
      setNotice("La table a été créée.");
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : "Impossible de créer la table.");
    } finally {
      setBusy(false);
    }
  }

  async function deleteTable(table: EventTable) {
    if (!eventId || !window.confirm(`Supprimer la table « ${table.name} » ?`)) return;
    setBusy(true);
    setError(null);
    setNotice(null);
    try {
      await apiFetch(`/api/v1/tables/${table.id}`, { method: "DELETE" }, { eventId, requestId: createRequestId() });
      setTables((current) => current.filter((item) => item.id !== table.id));
      setNotice("La table a été supprimée.");
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : "Impossible de supprimer la table.");
    } finally {
      setBusy(false);
    }
  }

  async function updateTable(table: EventTable) {
    if (!eventId) return;
    setBusy(true); setError(null); setNotice(null);
    try {
      const updated = await apiFetch<EventTable>(`/api/v1/tables/${table.id}`, { method: "PATCH", headers: { "Content-Type": "application/json" }, body: JSON.stringify(buildTableRequest(editName, editCapacity)) }, { eventId, requestId: createRequestId() });
      setTables((current) => current.map((item) => item.id === table.id ? updated : item)); setEditing(null); setNotice("La table a été mise à jour.");
    } catch (caught) { setError(caught instanceof Error ? caught.message : "Impossible de modifier la table."); } finally { setBusy(false); }
  }

  useEffect(() => {
    void params.then(({ eventId: id }) => { setEventId(id); void load(id); });
  }, [params]);

  return <div>
    <div className="mb-8"><p className="text-xs font-bold uppercase tracking-[0.2em] text-[var(--accent)]">Organisation</p><h1 className="mt-3 text-3xl font-semibold tracking-tight">Tables</h1><p className="mt-2 text-sm text-[var(--muted)]">Suivez les affectations sans perdre la capacité prévue.</p></div>
    {error && <Alert tone="danger" className="mb-6"><div className="flex flex-wrap items-center justify-between gap-3"><span>{error}</span>{eventId && <Button variant="secondary" size="sm" onClick={() => void load(eventId)}>Réessayer</Button>}</div></Alert>}
    {notice && <Alert tone="success" className="mb-6">{notice}</Alert>}
    <form className="mb-8 grid gap-3 border-y border-[var(--line)] py-5 md:grid-cols-[minmax(0,1fr)_10rem_auto]" onSubmit={(event) => { event.preventDefault(); void createTable(); }}>
      <Input value={name} onChange={(event) => setName(event.target.value)} placeholder="Nom de la table" aria-label="Nom de la table" />
      <Input type="number" min="1" value={capacity} onChange={(event) => setCapacity(event.target.value)} placeholder="Capacité" aria-label="Capacité" />
      <Button type="submit" disabled={busy || !name.trim()}>Créer</Button>
    </form>
    <div className="divide-y divide-[var(--line)] border-y border-[var(--line)]">{tables.length === 0 && !error ? <p className="px-2 py-12 text-sm text-[var(--muted)]">Aucune table n’est encore configurée.</p> : tables.map((table) => <div key={table.id} className="flex flex-wrap items-center justify-between gap-4 px-2 py-5">{editing === table.id ? <form className="grid w-full gap-3 sm:grid-cols-[minmax(0,1fr)_10rem_auto_auto]" onSubmit={(event) => { event.preventDefault(); void updateTable(table); }}><Input value={editName} onChange={(event) => setEditName(event.target.value)} aria-label="Nom de la table à modifier" required /><Input type="number" min="1" value={editCapacity} onChange={(event) => setEditCapacity(event.target.value)} aria-label="Capacité de la table à modifier" /><Button type="submit" disabled={busy}>Enregistrer</Button><Button type="button" variant="secondary" onClick={() => setEditing(null)}>Annuler</Button></form> : <><div><p className="font-semibold">{table.name}</p><p className="mt-1 text-sm text-[var(--muted)]">{table.invitationCount} invitation(s) affectée(s)</p></div><div className="flex items-center gap-3"><Badge>{table.assignedGuestsCount} places affectées</Badge>{table.capacity != null && <span className="text-sm text-[var(--muted)]">capacité {table.capacity}</span>}<Button variant="ghost" size="sm" disabled={busy} onClick={() => { setEditing(table.id); setEditName(table.name); setEditCapacity(table.capacity?.toString() ?? ""); }}>Modifier</Button><Button variant="ghost" size="sm" disabled={busy || table.invitationCount > 0} onClick={() => void deleteTable(table)}>Supprimer</Button></div></>}</div>)}</div>
  </div>;
}
