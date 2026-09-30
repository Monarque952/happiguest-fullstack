"use client";

import { useEffect, useState } from "react";
import { Alert } from "@/components/ui/alert";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { apiFetch } from "@/lib/api";
import { getSession } from "@/lib/session";
import type { OrganizerUser } from "@/lib/api";
import { OrganizerAccountShell } from "@/components/organizer-shell";

export default function ProfilePage() {
  const [user, setUser] = useState<OrganizerUser>(); const [error, setError] = useState<string | null>(null); const [message, setMessage] = useState<string | null>(null); const [currentPassword, setCurrentPassword] = useState(""); const [newPassword, setNewPassword] = useState(""); const [pending, setPending] = useState(false);
  useEffect(() => { void getSession().then((session) => setUser(session.user)).catch((e) => setError(e instanceof Error ? e.message : "Profil indisponible.")); }, []);
  async function changePassword(event: React.FormEvent<HTMLFormElement>) { event.preventDefault(); setPending(true); setError(null); setMessage(null); try { await apiFetch("/api/v1/auth/change-password", { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify({ currentPassword, newPassword }) }); setCurrentPassword(""); setNewPassword(""); setMessage("Votre mot de passe a été modifié."); } catch (e) { setError(e instanceof Error ? e.message : "Le changement de mot de passe a échoué."); } finally { setPending(false); } }
  return <OrganizerAccountShell><div className="mx-auto max-w-2xl"><div className="mb-8"><p className="text-xs font-bold uppercase tracking-[0.2em] text-[var(--accent)]">Compte</p><h1 className="mt-3 text-3xl font-semibold tracking-tight">Mon profil</h1><p className="mt-2 text-sm text-[var(--muted)]">Vos informations de session et votre rôle actuel.</p></div>{error && <Alert tone="danger" className="mb-5">{error}</Alert>}{message && <Alert tone="success" className="mb-5">{message}</Alert>}{user && <div className="space-y-5 border-y border-[var(--line)] py-6"><label className="block text-sm font-semibold">Nom affiché<Input className="mt-2" value={user.displayName} readOnly /></label><label className="block text-sm font-semibold">Identifiant<Input className="mt-2" value={user.username} readOnly /></label><div className="border-t border-[var(--line)] pt-6"><h2 className="font-semibold">Modifier le mot de passe</h2><p className="mt-1 text-sm text-[var(--muted)]">Utilisez un mot de passe différent de l’ancien et suffisamment robuste.</p><form className="mt-5 space-y-4" onSubmit={changePassword}><label className="block text-sm font-semibold">Mot de passe actuel<Input className="mt-2" type="password" value={currentPassword} onChange={(event) => setCurrentPassword(event.target.value)} required /></label><label className="block text-sm font-semibold">Nouveau mot de passe<Input className="mt-2" type="password" value={newPassword} onChange={(event) => setNewPassword(event.target.value)} minLength={10} required /></label><Button type="submit" disabled={pending}>{pending ? "Modification…" : "Enregistrer"}</Button></form></div><div className="flex items-center justify-between border-t border-[var(--line)] pt-5"><div><p className="text-sm font-semibold">Rôle actuel</p><p className="mt-1 text-sm text-[var(--muted)]">{user.role}</p></div></div></div>}</div></OrganizerAccountShell>;
}
