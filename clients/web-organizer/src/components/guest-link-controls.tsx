"use client";

import { useState } from "react";
import { Alert } from "@/components/ui/alert";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { apiFetch, type PublicGuestLinkResponse } from "@/lib/api";
import { createRequestId } from "@/lib/utils";

export function GuestLinkControls({ eventId, invitationId }: { eventId: string; invitationId: string }) {
  const [link, setLink] = useState<PublicGuestLinkResponse | null>(null);
  const [busy, setBusy] = useState(false);
  const [notice, setNotice] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  async function generate() {
    if (link && !window.confirm("Faire tourner ce lien invalidera immédiatement l’ancien lien. Continuer ?")) return;
    setBusy(true); setError(null); setNotice(null);
    try {
      const next = await apiFetch<PublicGuestLinkResponse>(`/api/v1/events/${eventId}/invitations/${invitationId}/guest-link`, { method: "POST" }, { eventId, requestId: createRequestId() });
      setLink(next); setNotice("Lien invité généré. Conservez-le ou copiez-le maintenant.");
    } catch (caught) { setError(caught instanceof Error ? caught.message : "Impossible de générer le lien invité."); } finally { setBusy(false); }
  }

  async function revoke() {
    if (!window.confirm("Révoquer ce lien empêchera l’accès de l’invité. Continuer ?")) return;
    setBusy(true); setError(null); setNotice(null);
    try {
      await apiFetch<void>(`/api/v1/events/${eventId}/invitations/${invitationId}/guest-link/revoke`, { method: "POST" }, { eventId, requestId: createRequestId() });
      setLink(null); setNotice("Le lien invité a été révoqué.");
    } catch (caught) { setError(caught instanceof Error ? caught.message : "Impossible de révoquer le lien invité."); } finally { setBusy(false); }
  }

  async function copy() {
    if (!link) return;
    await navigator.clipboard?.writeText(link.url);
    setNotice("Lien copié.");
  }

  return <div className="mt-3 space-y-2 border-t border-[var(--line)] pt-3">
    <p className="text-xs font-semibold uppercase tracking-wide text-[var(--muted)]">RSVP invité</p>
    {link ? <>
      <div className="flex flex-col gap-2 sm:flex-row"><Input readOnly value={link.url} aria-label="Lien invité" className="text-xs" /><Button type="button" variant="secondary" size="sm" onClick={() => void copy()}>Copier le lien</Button></div>
      <div className="flex flex-wrap gap-2"><Button type="button" variant="secondary" size="sm" disabled={busy} onClick={() => void generate()}>{busy ? "Génération…" : "Faire tourner le lien"}</Button><Button type="button" variant="danger" size="sm" disabled={busy} onClick={() => void revoke()}>Révoquer</Button></div>
    </> : <Button type="button" variant="secondary" size="sm" disabled={busy} onClick={() => void generate()}>{busy ? "Génération…" : "Créer le lien invité"}</Button>}
    {notice && <Alert tone="success">{notice}</Alert>}
    {error && <Alert tone="danger">{error}</Alert>}
  </div>;
}
