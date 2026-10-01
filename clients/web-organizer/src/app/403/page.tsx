import Link from "next/link";

export default function ForbiddenPage() {
  return <main className="grid min-h-screen place-items-center px-5 py-10">
    <section className="w-full max-w-lg border-y border-[var(--line)] py-10 sm:border-x sm:px-10">
      <p className="text-xs font-bold uppercase tracking-[0.2em] text-[var(--accent)]">HappiGuest</p>
      <h1 className="mt-3 text-3xl font-semibold tracking-tight">Accès non autorisé</h1>
      <p className="mt-3 text-sm leading-6 text-[var(--muted)]">Votre compte ne dispose pas des permissions nécessaires pour consulter cette page.</p>
      <div className="mt-8 flex flex-wrap gap-3"><Link href="/events" className="rounded-md bg-[var(--brand)] px-4 py-2 text-sm font-semibold text-white">Choisir un événement</Link><Link href="/profile" className="rounded-md border border-[var(--line)] px-4 py-2 text-sm font-semibold text-[var(--foreground)]">Mon profil</Link></div>
    </section>
  </main>;
}
