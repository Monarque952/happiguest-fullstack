"use client";

import { useEffect, useState } from "react";
import { Alert } from "@/components/ui/alert";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { apiFetch, type EventMembership, type EventUserDirectoryEntry } from "@/lib/api";
import { buildMembershipRequest } from "@/lib/organizer-actions";
import { createRequestId } from "@/lib/utils";

const roles = ["EVENT_MANAGER", "SUPERVISOR", "CHECKIN_AGENT", "VENDOR"];

export default function TeamPage({ params }: { params: Promise<{ eventId: string }> }) {
  const [eventId, setEventId] = useState<string>();
  const [members, setMembers] = useState<EventMembership[]>([]);
  const [directory, setDirectory] = useState<EventUserDirectoryEntry[]>([]);
  const [userId, setUserId] = useState("");
  const [role, setRole] = useState(roles[0]);
  const [error, setError] = useState<string | null>(null);
  const [notice, setNotice] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  async function load(id: string) {
    setError(null);
    try {
      const context = { eventId: id, requestId: createRequestId() };
      const [listedMembers, listedUsers] = await Promise.all([
        apiFetch<EventMembership[]>(`/api/v1/events/${id}/memberships`, {}, context),
        apiFetch<EventUserDirectoryEntry[]>(`/api/v1/events/${id}/user-directory?page=0&size=100`, {}, context),
      ]);
      setMembers(listedMembers); setDirectory(listedUsers);
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : "L’équipe est indisponible.");
    }
  }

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
    if (!eventId || !window.confirm("Révoquer l’accès de ce membre à l’événement ?")) return;
    setBusy(true);
    setError(null);
    setNotice(null);
    try {
      const revoked = await apiFetch<EventMembership>(`/api/v1/events/${eventId}/memberships/${member.id}/revoke`, { method: "POST" }, { eventId, requestId: createRequestId() });
      setMembers((current) => current.map((item) => item.id === revoked.id ? revoked : item));
      setNotice("L’accès du membre a été révoqué.");
    } catch (caught) {
      setError(caught instanceof Error ? caught.message : "Impossible de révoquer ce membre.");
    } finally {
      setBusy(false);
    }
  }

  useEffect(() => {
    void params.then(({ eventId: id }) => { setEventId(id); void load(id); });
  }, [params]);

  return <div>
    <div className="mb-8">
      <p className="text-xs font-bold uppercase tracking-[0.2em] text-[var(--accent)]">Collaboration</p>
      <h1 className="mt-3 text-3xl font-semibold tracking-tight">Équipe événementielle</h1>
      <p className="mt-2 text-sm text-[var(--muted)]">Les membres et leurs autorisations sont pilotés par l’API.</p>
    </div>
    {error && <Alert tone="danger" className="mb-6"><div className="flex flex-wrap items-center justify-between gap-3"><span>{error}</span>{eventId && <Button variant="secondary" size="sm" onClick={() => void load(eventId)}>Réessayer</Button>}</div></Alert>}
    {notice && <Alert tone="success" className="mb-6">{notice}</Alert>}
    <form className="mb-8 grid gap-3 border-y border-[var(--line)] py-5 md:grid-cols-[minmax(0,1fr)_auto_auto]" onSubmit={(event) => { event.preventDefault(); void addMember(); }}>
      <select className="h-10 rounded-md border border-[var(--line)] bg-white px-3 text-sm" value={userId} onChange={(event) => setUserId(event.target.value)} aria-label="Utilisateur à ajouter"><option value="">Sélectionner un utilisateur</option>{directory.filter((user) => !members.some((member) => member.userId === user.id && member.status === "ACTIVE")).map((user) => <option key={user.id} value={user.id}>{user.displayName} · {user.username}</option>)}</select>
      <select className="h-10 rounded-md border border-[var(--line)] bg-white px-3 text-sm" value={role} onChange={(event) => setRole(event.target.value)} aria-label="Rôle événementiel">
        {roles.map((item) => <option key={item} value={item}>{item}</option>)}
      </select>
      <Button type="submit" disabled={busy || !userId.trim()}>Ajouter</Button>
    </form>
    <div className="divide-y divide-[var(--line)] border-y border-[var(--line)]">
      {members.length === 0 && !error ? <p className="px-2 py-12 text-sm text-[var(--muted)]">Aucun membre n’est visible pour cet événement.</p> : members.map((member) => <div key={member.id} className="flex flex-wrap items-center justify-between gap-4 px-2 py-5">
        <div><p className="font-semibold">{member.displayName || member.username || `Utilisateur ${member.userId.slice(0, 8)}…`}</p><p className="mt-1 text-sm text-[var(--muted)]">{member.username ? `${member.username} · ` : ""}{member.role}</p></div>
        <div className="flex items-center gap-3"><Badge className={member.status === "ACTIVE" ? "bg-green-100 text-green-800" : "bg-slate-100 text-slate-600"}>{member.status}</Badge>{member.status === "ACTIVE" && <Button variant="ghost" size="sm" disabled={busy} onClick={() => void revokeMember(member)}>Révoquer</Button>}</div>
      </div>)}
    </div>
  </div>;
}
