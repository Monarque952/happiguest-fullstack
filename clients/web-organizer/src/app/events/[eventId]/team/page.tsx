"use client";

import { useCallback, useEffect, useState } from "react";
import { Alert } from "@/components/ui/alert";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { ConfirmDialog } from "@/components/ui/confirm-dialog";
import { Input } from "@/components/ui/input";
import { apiFetch, type EventMembership } from "@/lib/api";
import { buildMembershipRequest, buildMembershipUpdateRequest } from "@/lib/organizer-actions";
import { createRequestId } from "@/lib/utils";
import { useVisibleRefresh } from "@/lib/use-visible-refresh";

const roles = ["EVENT_MANAGER", "SUPERVISOR", "CHECKIN_AGENT", "VENDOR"];

export default function TeamPage({ params }: { params: Promise<{ eventId: string }> }) {
  const [eventId, setEventId] = useState<string>();
  const [members, setMembers] = useState<EventMembership[]>([]);
  const [userId, setUserId] = useState("");
  const [role, setRole] = useState(roles[0]);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);
  const [memberToRevoke, setMemberToRevoke] = useState<EventMembership | null>(null);
  const [memberToEdit, setMemberToEdit] = useState<EventMembership | null>(null);
  const [editRole, setEditRole] = useState(roles[0]);
  const [editExpiresAt, setEditExpiresAt] = useState("");

  const load = useCallback(async (id: string) => {
    setError(null);
    try {
      setMembers(await apiFetch<EventMembership[]>(`/api/v1/events/${id}/memberships`, {}, { eventId: id, requestId: createRequestId() }));
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : "L’équipe est indisponible.");
    }
  }, []);

  async function addMember() {
    if (!eventId || !userId.trim()) return;
    setBusy(true);
    setError(null);
    setNotice(null);
    try {
      const member = await apiFetch<EventMembership>(`/api/v1/events/${eventId}/memberships`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(buildMembershipRequest(userId, role)),
      }, { eventId, requestId: createRequestId() });
      setMembers((current) => [...current, member]);
      setUserId("");
      setNotice("Le membre a été ajouté.");
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : "Impossible d’ajouter ce membre.");
    } finally {
      setBusy(false);
    }
  }

  async function revokeMember(member: EventMembership) {
    if (!eventId) return;
    setBusy(true);
    setError(null);
    setNotice(null);
    try {
      const revoked = await apiFetch<EventMembership>(`/api/v1/events/${eventId}/memberships/${member.id}/revoke`, { method: "POST" }, { eventId, requestId: createRequestId() });
      setMembers((current) => current.map((item) => item.id === revoked.id ? revoked : item));
      setMemberToRevoke(null);
      setNotice("L’accès du membre a été révoqué.");
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : "Impossible de révoquer ce membre.");
    } finally {
      setBusy(false);
    }
  }

  async function updateMember(member: EventMembership) {
    if (!eventId) return;
    setBusy(true); setError(null); setNotice(null);
    try {
      const updated = await apiFetch<EventMembership>(`/api/v1/events/${eventId}/memberships/${member.id}`, { method: "PATCH", headers: { "Content-Type": "application/json" }, body: JSON.stringify(buildMembershipUpdateRequest(editRole, editExpiresAt)) }, { eventId, requestId: createRequestId() });
      setMembers((current) => current.map((item) => item.id === updated.id ? updated : item));
      setMemberToEdit(null); setNotice("Les autorisations du membre ont été mises à jour.");
    } catch (caught) { setError(caught instanceof Error ? caught.message : "Impossible de modifier ce membre."); } finally { setBusy(false); }
  }

  async function restoreMember(member: EventMembership) {
    if (!eventId) return;
    setBusy(true); setError(null); setNotice(null);
    try {
      const restored = await apiFetch<EventMembership>(`/api/v1/events/${eventId}/memberships/${member.id}/restore`, { method: "POST" }, { eventId, requestId: createRequestId() });
      setMembers((current) => current.map((item) => item.id === restored.id ? restored : item));
      setNotice("L’accès du membre a été restauré.");
    } catch (caught) { setError(caught instanceof Error ? caught.message : "Impossible de restaurer ce membre."); } finally { setBusy(false); }
  }

  useEffect(() => {
    void params.then(({ eventId: id }) => { setEventId(id); });
  }, [params]);
  useVisibleRefresh(() => eventId ? load(eventId) : undefined, { enabled: Boolean(eventId) });

  return <div>
    <div className="mb-8">
      <p className="text-xs font-bold uppercase tracking-[0.2em] text-[var(--accent)]">Collaboration</p>
      <h1 className="mt-3 text-3xl font-semibold tracking-tight">Équipe événementielle</h1>
      <p className="mt-2 text-sm text-[var(--muted)]">Les membres et leurs autorisations sont pilotés par l’API.</p>
    </div>
    {error && <Alert tone="danger" className="mb-6"><div className="flex flex-wrap items-center justify-between gap-3"><span>{error}</span>{eventId && <Button variant="secondary" size="sm" onClick={() => void load(eventId)}>Réessayer</Button>}</div></Alert>}
    {notice && <Alert tone="success" className="mb-6">{notice}</Alert>}
    <form className="mb-8 grid gap-3 border-y border-[var(--line)] py-5 md:grid-cols-[minmax(0,1fr)_auto_auto]" onSubmit={(event) => { event.preventDefault(); void addMember(); }}>
      <Input value={userId} onChange={(event) => setUserId(event.target.value)} placeholder="UUID de l’utilisateur" aria-label="UUID de l’utilisateur" />
      <select className="h-10 rounded-md border border-[var(--line)] bg-white px-3 text-sm" value={role} onChange={(event) => setRole(event.target.value)} aria-label="Rôle événementiel">
        {roles.map((item) => <option key={item} value={item}>{item}</option>)}
      </select>
      <Button type="submit" disabled={busy || !userId.trim()}>Ajouter</Button>
    </form>
    <div className="divide-y divide-[var(--line)] border-y border-[var(--line)]">
      {members.length === 0 && !error ? <p className="px-2 py-12 text-sm text-[var(--muted)]">Aucun membre n’est visible pour cet événement.</p> : members.map((member) => <div key={member.id} className="flex flex-wrap items-center justify-between gap-4 px-2 py-5">
        <div><p className="font-semibold">{member.displayName || member.username || `Utilisateur ${member.userId.slice(0, 8)}…`}</p><p className="mt-1 text-sm text-[var(--muted)]">{member.username ? `${member.username} · ` : ""}{member.role}</p></div>
        <div className="flex flex-wrap items-center gap-3"><Badge className={member.status === "ACTIVE" ? "bg-green-100 text-green-800" : "bg-slate-100 text-slate-600"}>{member.status}</Badge>{member.status === "ACTIVE" ? <><Button variant="ghost" size="sm" disabled={busy} onClick={() => { setMemberToEdit(member); setEditRole(member.role); setEditExpiresAt(member.expiresAt ? member.expiresAt.slice(0, 16) : ""); }}>Modifier</Button><Button variant="ghost" size="sm" disabled={busy} onClick={() => setMemberToRevoke(member)}>Révoquer</Button></> : <Button variant="ghost" size="sm" disabled={busy} onClick={() => void restoreMember(member)}>Restaurer</Button>}</div>
      </div>)}
    </div>
    {memberToEdit && <form className="mt-6 grid gap-3 border-y border-[var(--line)] py-5 sm:grid-cols-[1fr_1fr_auto]" onSubmit={(event) => { event.preventDefault(); void updateMember(memberToEdit); }}><label className="text-sm font-semibold">Rôle<select className="mt-2 h-10 w-full rounded-md border border-[var(--line)] bg-white px-3 text-sm" value={editRole} onChange={(event) => setEditRole(event.target.value)}>{roles.map((item) => <option key={item}>{item}</option>)}</select></label><label className="text-sm font-semibold">Expiration (facultative)<Input className="mt-2" type="datetime-local" value={editExpiresAt} onChange={(event) => setEditExpiresAt(event.target.value)} /></label><div className="flex items-end gap-2"><Button type="submit" disabled={busy}>Enregistrer</Button><Button type="button" variant="secondary" disabled={busy} onClick={() => setMemberToEdit(null)}>Annuler</Button></div></form>}
    <ConfirmDialog open={memberToRevoke !== null} title="Révoquer l’accès ?" description="Ce membre ne pourra plus accéder à cet événement tant que son accès ne sera pas rétabli par l’API." confirmLabel="Révoquer" busy={busy} onCancel={() => setMemberToRevoke(null)} onConfirm={() => { if (memberToRevoke) void revokeMember(memberToRevoke); }} />
  </div>;
}
