"use client";

import { useCallback, useEffect, useState } from "react";
import { Alert } from "@/components/ui/alert";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { ConfirmDialog } from "@/components/ui/confirm-dialog";
import { Input } from "@/components/ui/input";
import { apiFetch, type EventTable } from "@/lib/api";
import { createRequestId } from "@/lib/utils";
import { buildTableRequest } from "@/lib/organizer-actions";
import { useVisibleRefresh } from "@/lib/use-visible-refresh";

export default function TablesPage({ params }: { params: Promise<{ eventId: string }> }) {
  const [eventId, setEventId] = useState<string>();
  const [tables, setTables] = useState<EventTable[]>([]);
  const [editing, setEditing] = useState<EventTable>();
  const [name, setName] = useState("");
  const [capacity, setCapacity] = useState("");
  const [notes, setNotes] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);
  const [tableToDelete, setTableToDelete] = useState<EventTable | null>(null);

  const load = useCallback(async (id: string) => {
    setError(null);
    try { setTables(await apiFetch<EventTable[]>("/api/v1/tables", {}, { eventId: id, requestId: createRequestId() })); }
    catch (caught) { setError(caught instanceof Error ? caught.message : "Les tables sont indisponibles."); }
  }, []);

  function resetEditor() { setEditing(undefined); setName(""); setCapacity(""); setNotes(""); }

  function startEdit(table: EventTable) { setEditing(table); setName(table.name); setCapacity(table.capacity == null ? "" : String(table.capacity)); setNotes(table.notes ?? ""); setNotice(null); }

  async function saveTable() {
    if (!eventId || !name.trim()) return;
    setBusy(true); setError(null); setNotice(null);
    try {
      const body = buildTableRequest(name, capacity, notes);
      if (editing) {
        const updated = await apiFetch<EventTable>(`/api/v1/tables/${editing.id}`, { method: "PATCH", headers: { "Content-Type": "application/json" }, body: JSON.stringify(body) }, { eventId, requestId: createRequestId() });
        setTables((current) => current.map((item) => item.id === updated.id ? updated : item));
        setNotice("La table a été mise à jour.");
      } else {
        const created = await apiFetch<EventTable>("/api/v1/tables", { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify(body) }, { eventId, requestId: createRequestId() });
        setTables((current) => [...current, created]);
        setNotice("La table a été créée.");
      }
      resetEditor();
    } catch (caught) { setError(caught instanceof Error ? caught.message : "Impossible d’enregistrer la table."); } finally { setBusy(false); }
  }

  async function deleteTable(table: EventTable) {
    if (!eventId) return;
    setBusy(true); setError(null); setNotice(null);
    try { await apiFetch(`/api/v1/tables/${table.id}`, { method: "DELETE" }, { eventId, requestId: createRequestId() }); setTables((current) => current.filter((item) => item.id !== table.id)); setTableToDelete(null); setNotice("La table a été supprimée."); }
    catch (caught) { setError(caught instanceof Error ? caught.message : "Impossible de supprimer la table."); } finally { setBusy(false); }
  }

  useEffect(() => { void params.then(({ eventId: id }) => { setEventId(id); }); }, [params]);
  useVisibleRefresh(() => eventId ? load(eventId) : undefined, { enabled: Boolean(eventId) });

  return <div>
    <div className="mb-8"><p className="text-xs font-bold uppercase tracking-[0.2em] text-[var(--accent)]">Organisation</p><h1 className="mt-3 text-3xl font-semibold tracking-tight">Tables</h1><p className="mt-2 text-sm text-[var(--muted)]">Suivez les affectations sans perdre la capacité prévue.</p></div>
    {error && <Alert tone="danger" className="mb-6"><div className="flex flex-wrap items-center justify-between gap-3"><span>{error}</span>{eventId && <Button variant="secondary" size="sm" onClick={() => void load(eventId)}>Réessayer</Button>}</div></Alert>}
    {notice && <Alert tone="success" className="mb-6">{notice}</Alert>}
    <form className="mb-8 grid gap-3 border-y border-[var(--line)] py-5 md:grid-cols-[minmax(0,1fr)_10rem_minmax(0,1fr)_auto]" onSubmit={(event) => { event.preventDefault(); void saveTable(); }}>
      <div className="md:col-span-4 flex items-center justify-between"><h2 className="font-semibold">{editing ? "Modifier la table" : "Créer une table"}</h2>{editing && <Button type="button" variant="ghost" size="sm" onClick={resetEditor}>Annuler</Button>}</div>
      <Input value={name} onChange={(event) => setName(event.target.value)} placeholder="Nom de la table" aria-label="Nom de la table" />
      <Input type="number" min="1" value={capacity} onChange={(event) => setCapacity(event.target.value)} placeholder="Capacité" aria-label="Capacité" />
      <Input value={notes} onChange={(event) => setNotes(event.target.value)} placeholder="Notes (optionnel)" aria-label="Notes de la table" />
      <Button type="submit" disabled={busy || !name.trim()}>{busy ? "Enregistrement…" : editing ? "Enregistrer" : "Créer"}</Button>
    </form>
    <div className="divide-y divide-[var(--line)] border-y border-[var(--line)]">{tables.length === 0 && !error ? <p className="px-2 py-12 text-sm text-[var(--muted)]">Aucune table n’est encore configurée.</p> : tables.map((table) => <div key={table.id} className="flex flex-wrap items-center justify-between gap-4 px-2 py-5"><div><p className="font-semibold">{table.name}</p><p className="mt-1 text-sm text-[var(--muted)]">{table.invitationCount} invitation(s) affectée(s){table.notes ? ` · ${table.notes}` : ""}</p></div><div className="flex flex-wrap items-center gap-3"><Badge>{table.assignedGuestsCount} places affectées</Badge>{table.capacity != null && <span className="text-sm text-[var(--muted)]">capacité {table.capacity}</span>}<Button variant="secondary" size="sm" disabled={busy} onClick={() => startEdit(table)}>Modifier</Button><Button variant="ghost" size="sm" disabled={busy || table.invitationCount > 0} onClick={() => setTableToDelete(table)}>Supprimer</Button></div></div>)}</div>
    <ConfirmDialog open={tableToDelete !== null} title="Supprimer cette table ?" description={tableToDelete ? `La table « ${tableToDelete.name} » sera supprimée définitivement.` : "Cette action est définitive."} confirmLabel="Supprimer" busy={busy} onCancel={() => setTableToDelete(null)} onConfirm={() => { if (tableToDelete) void deleteTable(tableToDelete); }} />
  </div>;
}
