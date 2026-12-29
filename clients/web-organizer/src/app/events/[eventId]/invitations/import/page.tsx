"use client";

import Link from "next/link";
import { ArrowLeft } from "lucide-react";
import { useEffect, useState } from "react";
import { Alert } from "@/components/ui/alert";
import { Button } from "@/components/ui/button";
import { InvitationImportPanel } from "@/components/invitation-import-panel";

export default function InvitationImportPage({ params }: { params: Promise<{ eventId: string }> }) {
  const [eventId, setEventId] = useState<string | null>(null);
  useEffect(() => { void params.then(({ eventId: id }) => setEventId(id)); }, [params]);

  if (!eventId) return <p className="text-sm text-[var(--muted)]">Chargement de l’import…</p>;
  return <div className="w-full">
    <div className="mb-8 flex flex-wrap items-end justify-between gap-4">
      <div><p className="text-xs font-bold uppercase tracking-[0.2em] text-[var(--accent)]">Invitations</p><h1 className="mt-3 text-3xl font-semibold tracking-tight">Importer un fichier CSV</h1><p className="mt-2 text-sm text-[var(--muted)]">Ajoutez les invitations de l’événement en une seule opération contrôlée.</p></div>
      <Link href={`/events/${eventId}/invitations`}><Button type="button" variant="secondary"><ArrowLeft className="h-4 w-4" aria-hidden="true" /> Retour aux invitations</Button></Link>
    </div>
    <Alert tone="neutral" className="mb-6">Le serveur vérifie les droits, les quotas, les doublons et l’émission des credentials. Le portail ne conserve pas le QR retourné par l’API.</Alert>
    <InvitationImportPanel eventId={eventId} />
  </div>;
}
