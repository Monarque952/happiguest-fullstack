"use client";

import Link from "next/link";
import { useEffect } from "react";
import { shouldLogDetailedClientError } from "@/lib/ui-state";

export default function OrganizerError({ error, reset }: { error: Error & { digest?: string }; reset: () => void }) {
  useEffect(() => { if (shouldLogDetailedClientError(process.env.NODE_ENV)) console.error(error); }, [error]);
  return <main className="grid min-h-screen place-items-center px-5 py-10">
    <section className="w-full max-w-lg border-y border-[var(--line)] py-10 sm:border-x sm:px-10">
      <p className="text-xs font-bold uppercase tracking-[0.2em] text-[var(--accent)]">HappiGuest</p>
      <h1 className="mt-3 text-3xl font-semibold tracking-tight">Une erreur est survenue</h1>
      <p className="mt-3 text-sm leading-6 text-[var(--muted)]">Le client n’a pas pu terminer cette opération. Vous pouvez réessayer ou revenir à vos événements.</p>
      <div className="mt-8 flex flex-wrap gap-3"><button type="button" onClick={() => reset()} className="rounded-md bg-[var(--brand)] px-4 py-2 text-sm font-semibold text-white">Réessayer</button><Link href="/events" className="rounded-md border border-[var(--line)] px-4 py-2 text-sm font-semibold text-[var(--foreground)]">Retour aux événements</Link></div>
    </section>
  </main>;
}
