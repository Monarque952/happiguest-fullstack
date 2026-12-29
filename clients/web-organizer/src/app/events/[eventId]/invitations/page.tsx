"use client";

import Link from "next/link";
import { RefreshCw, Search, Upload } from "lucide-react";
import { useCallback, useEffect, useState } from "react";
import { Alert } from "@/components/ui/alert";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { ReasonDialog } from "@/components/ui/reason-dialog";
import { Input } from "@/components/ui/input";
import { apiFetch, type EventTable, type InvitationSummary, type Page } from "@/lib/api";
import { createRequestId } from "@/lib/utils";
import { buildInvitationRequest, buildInvitationUpdateRequest, getInvitationStatusActions } from "@/lib/organizer-actions";
import { useVisibleRefresh } from "@/lib/use-visible-refresh";
import { GuestLinkControls } from "@/components/guest-link-controls";

type StatusAction = "block" | "unblock" | "cancel";

export default function InvitationsPage({ params }: { params: Promise<{ eventId: string }> }) {
  const [eventId, setEventId] = useState<string>();
  const [query, setQuery] = useState("");
  const [data, setData] = useState<Page<InvitationSummary>>();
  const [tables, setTables] = useState<EventTable[]>([]);
  const [editing, setEditing] = useState<InvitationSummary>();
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [displayName, setDisplayName] = useState("");
  const [qrValue, setQrValue] = useState("");
  const [type, setType] = useState<InvitationSummary["type"]>("SINGLE");
  const [capacity, setCapacity] = useState("1");
  const [guestNames, setGuestNames] = useState("");
  const [tableId, setTableId] = useState("");
  const [pendingStatus, setPendingStatus] = useState<{ item: InvitationSummary; action: StatusAction } | null>(null);

  const load = useCallback(async (id: string, search: string) => {
    setLoading(true);
    setError(null);
    try {
      const [result, tableResult] = await Promise.all([
        apiFetch<InvitationSummary[]>(`/api/v1/invitations?query=${encodeURIComponent(search)}&page=0&size=50`, {}, { eventId: id, requestId: createRequestId() }),
        apiFetch<EventTable[]>("/api/v1/tables", {}, { eventId: id, requestId: createRequestId() }),
      ]);
      setData({ items: result, page: 0, size: 50, hasNext: result.length === 50 });
      setTables(tableResult);
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : "Les invitations sont indisponibles.");
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { void params.then(({ eventId: id }) => { setEventId(id); }); }, [params]);
  useVisibleRefresh(() => eventId ? load(eventId, query) : undefined, { enabled: Boolean(eventId) });

  function resetEditor() {
    setEditing(undefined);
    setDisplayName("");
    setQrValue("");
    setGuestNames("");
    setCapacity("1");
    setTableId("");
  }

  function startEdit(item: InvitationSummary) {
    setEditing(item);
    setDisplayName(item.displayName);
    setGuestNames(item.guests.map((guest) => guest.name).join(", "));
    setCapacity(String(item.capacity));
    setType(item.type);
    setTableId(item.tableId ?? "");
    setNotice(null);
  }

  async function createInvitation() {
    if (!eventId || !displayName.trim() || !qrValue.trim()) return;
    setBusy(true); setError(null); setNotice(null);
    try {
      await apiFetch<InvitationSummary>("/api/v1/invitations", { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify(buildInvitationRequest({ qrValue, displayName, type, capacity, guestNames })) }, { eventId, requestId: createRequestId() });
      resetEditor();
      setNotice("L’invitation a été créée.");
      await load(eventId, query);
    } catch (caught) { setError(caught instanceof Error ? caught.message : "Impossible de créer l’invitation."); } finally { setBusy(false); }
  }

  async function updateInvitation() {
    if (!eventId || !editing) return;
    setBusy(true); setError(null); setNotice(null);
    try {
      await apiFetch<InvitationSummary>(`/api/v1/invitations/${editing.id}`, { method: "PATCH", headers: { "Content-Type": "application/json" }, body: JSON.stringify(buildInvitationUpdateRequest({ displayName, type, capacity, guestNames, tableId })) }, { eventId, requestId: createRequestId() });
      resetEditor();
      setNotice("L’invitation a été mise à jour.");
      await load(eventId, query);
    } catch (caught) { setError(caught instanceof Error ? caught.message : "Impossible de modifier l’invitation."); } finally { setBusy(false); }
  }

  async function changeStatus(item: InvitationSummary, action: StatusAction, reason: string) {
    if (!eventId) return;
    setPendingStatus(null);
    setBusy(true); setError(null); setNotice(null);
    try {
      await apiFetch<InvitationSummary>(`/api/v1/invitations/${item.id}/${action}`, { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify({ reason }) }, { eventId, requestId: createRequestId() });
      setNotice(action === "cancel" ? "L’invitation a été annulée." : action === "block" ? "L’invitation a été bloquée." : "L’invitation a été débloquée.");
      await load(eventId, query);
    } catch (caught) { setError(caught instanceof Error ? caught.message : "Impossible de modifier l’état de l’invitation."); } finally { setBusy(false); }
  }

  const isEditing = Boolean(editing);
  return <div>
    <div className="mb-8 flex flex-wrap items-end justify-between gap-4"><div><p className="text-xs font-bold uppercase tracking-[0.2em] text-[var(--accent)]">Préparation</p><h1 className="mt-3 text-3xl font-semibold tracking-tight">Invitations</h1><p className="mt-2 text-sm text-[var(--muted)]">Retrouvez les invités et l’état de chaque invitation.</p></div><div className="flex flex-wrap gap-2">{eventId && <Link href={`/events/${eventId}/invitations/import`}><Button type="button" variant="secondary"><Upload size={15} /> Importer un CSV</Button></Link>}{eventId && <Button variant="ghost" size="sm" onClick={() => void load(eventId, query)}><RefreshCw size={15} /> Actualiser</Button>}</div></div>
    {error && <Alert tone="danger" className="mb-6"><div className="flex flex-wrap items-center justify-between gap-3"><span>{error}</span>{eventId && <Button variant="secondary" size="sm" onClick={() => void load(eventId, query)}>Réessayer</Button>}</div></Alert>}
    {notice && <Alert tone="success" className="mb-6">{notice}</Alert>}
    <form className="mb-7 grid gap-3 border-y border-[var(--line)] py-5 md:grid-cols-2" onSubmit={(event) => { event.preventDefault(); void (isEditing ? updateInvitation() : createInvitation()); }}>
      <div className="md:col-span-2 flex items-center justify-between"><h2 className="font-semibold">{isEditing ? "Modifier l’invitation" : "Créer une invitation"}</h2>{isEditing && <Button type="button" variant="ghost" size="sm" onClick={resetEditor}>Annuler</Button>}</div>
      <Input value={displayName} onChange={(event) => setDisplayName(event.target.value)} placeholder="Nom de l’invitation" aria-label="Nom de l’invitation" />
      {!isEditing && <Input value={qrValue} onChange={(event) => setQrValue(event.target.value)} placeholder="QR existant" aria-label="QR existant" />}
      <Input value={guestNames} onChange={(event) => setGuestNames(event.target.value)} placeholder="Invités, séparés par des virgules" aria-label="Invités" />
      <div className="flex gap-3"><select className="h-10 flex-1 rounded-md border border-[var(--line)] bg-white px-3 text-sm" value={type} onChange={(event) => { const next = event.target.value as InvitationSummary["type"]; setType(next); setCapacity(next === "SINGLE" ? "1" : next === "COUPLE" ? "2" : capacity); }} aria-label="Type">{["SINGLE", "COUPLE", "GROUP"].map((item) => <option key={item}>{item}</option>)}</select><Input className="w-28" type="number" min="1" value={capacity} onChange={(event) => setCapacity(event.target.value)} placeholder="Capacité" aria-label="Capacité" /></div>
      <label className="text-sm font-semibold">Table associée<select className="mt-2 h-10 w-full rounded-md border border-[var(--line)] bg-white px-3 text-sm font-normal" value={tableId} onChange={(event) => setTableId(event.target.value)} aria-label="Table associée"><option value="">Aucune table</option>{tables.map((table) => <option key={table.id} value={table.id}>{table.name}{table.capacity ? ` · ${table.capacity} places` : ""}</option>)}</select></label>
      <div className="flex items-end"><Button type="submit" disabled={busy || !displayName.trim() || (!isEditing && !qrValue.trim())}>{busy ? "Enregistrement…" : isEditing ? "Enregistrer" : "Créer"}</Button></div>
    </form>
    <form className="mb-7 flex w-full gap-2" onSubmit={(event) => { event.preventDefault(); if (eventId) void load(eventId, query); }}><Input value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Rechercher une invitation, un invité ou une table" aria-label="Rechercher" /><Button type="submit" variant="secondary"><Search size={16} /> Rechercher</Button></form>
    {!loading && data && data.items.length > 0 && <div className="mb-6 space-y-3 md:hidden">{data.items.map((item) => { const actions = getInvitationStatusActions(item.status); return <article key={`mobile-${item.id}`} className="space-y-4 border-y border-[var(--line)] px-1 py-5"><div className="flex items-start justify-between gap-3"><div><h2 className="font-semibold">{item.displayName}</h2><p className="mt-1 text-xs text-[var(--muted)]">{item.type} · {item.guests.length} invité(s)</p></div><Badge>{item.status}</Badge></div><dl className="grid grid-cols-2 gap-3 text-sm"><div><dt className="text-xs text-[var(--muted)]">Invités</dt><dd className="mt-1">{item.guests.map((guest) => guest.name).join(", ") || "—"}</dd></div><div><dt className="text-xs text-[var(--muted)]">Table</dt><dd className="mt-1 text-[var(--muted)]">{item.tableName ?? "Non attribuée"}</dd></div><div><dt className="text-xs text-[var(--muted)]">Entrées</dt><dd className="mt-1">{item.admittedCount}/{item.capacity}</dd></div></dl><div className="flex flex-wrap gap-2"><Button type="button" variant="secondary" size="sm" disabled={busy || !actions.canEdit} onClick={() => startEdit(item)}>Modifier</Button>{actions.statusAction === "unblock" ? <Button type="button" variant="secondary" size="sm" disabled={busy} onClick={() => setPendingStatus({ item, action: "unblock" })}>Débloquer</Button> : actions.canCancel && <Button type="button" variant="ghost" size="sm" disabled={busy} onClick={() => setPendingStatus({ item, action: "block" })}>Bloquer</Button>}{actions.canCancel && <Button type="button" variant="danger" size="sm" disabled={busy} onClick={() => setPendingStatus({ item, action: "cancel" })}>Annuler</Button>}</div></article>; })}</div>}    {loading && !data ? <p className="text-sm text-[var(--muted)]">Chargement…</p> : data?.items.length === 0 ? <div className="border-y border-[var(--line)] py-12 text-center text-sm text-[var(--muted)]">Aucune invitation ne correspond à votre recherche.</div> : <div className="hidden overflow-x-auto border-y md:block border-[var(--line)]"><table className="w-full min-w-[920px] text-left text-sm"><thead><tr className="border-b border-[var(--line)] text-xs uppercase tracking-wide text-[var(--muted)]"><th className="px-2 py-4 font-semibold">Invitation</th><th className="px-2 py-4 font-semibold">Invités</th><th className="px-2 py-4 font-semibold">Table</th><th className="px-2 py-4 font-semibold">État</th><th className="px-2 py-4 font-semibold">Entrées</th><th className="px-2 py-4 font-semibold">Actions</th></tr></thead><tbody>{data?.items.map((item) => <tr key={item.id} className="border-b border-[var(--line)] last:border-0"><td className="px-2 py-4 font-semibold">{item.displayName}<div className="mt-1 text-xs font-normal text-[var(--muted)]">{item.type}</div></td><td className="px-2 py-4">{item.guests.map((guest) => guest.name).join(", ") || "—"}</td><td className="px-2 py-4 text-[var(--muted)]">{item.tableName ?? "Non attribuée"}</td><td className="px-2 py-4"><Badge>{item.status}</Badge></td><td className="px-2 py-4">{item.admittedCount}/{item.capacity}</td><td className="px-2 py-4"><div className="flex flex-wrap gap-2"><Button type="button" variant="secondary" size="sm" disabled={busy || !getInvitationStatusActions(item.status).canEdit} onClick={() => startEdit(item)}>Modifier</Button>{getInvitationStatusActions(item.status).statusAction === "unblock" ? <Button type="button" variant="secondary" size="sm" disabled={busy} onClick={() => setPendingStatus({ item, action: "unblock" })}>Débloquer</Button> : getInvitationStatusActions(item.status).canCancel && <Button type="button" variant="ghost" size="sm" disabled={busy} onClick={() => setPendingStatus({ item, action: "block" })}>Bloquer</Button>}{getInvitationStatusActions(item.status).canCancel && <Button type="button" variant="danger" size="sm" disabled={busy} onClick={() => setPendingStatus({ item, action: "cancel" })}>Annuler</Button>}</div></td></tr>)}</tbody></table></div>}
    {eventId && editing && <GuestLinkControls eventId={eventId} invitationId={editing.id} />}
    <ReasonDialog key={pendingStatus ? `${pendingStatus.item.id}-${pendingStatus.action}` : "closed"} open={pendingStatus !== null} title={pendingStatus?.action === "cancel" ? "Annuler l’invitation ?" : "Modifier l’état de l’invitation ?"} description="Un motif est requis et sera transmis au journal d’audit." busy={busy} onCancel={() => setPendingStatus(null)} onConfirm={(reason) => { if (pendingStatus) void changeStatus(pendingStatus.item, pendingStatus.action, reason); }} />
  </div>;
}
