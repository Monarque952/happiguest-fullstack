import Link from "next/link";

export default function NotFound() { return <main className="grid min-h-screen place-items-center px-5 text-center"><div><p className="text-sm font-semibold text-[var(--accent)]">404</p><h1 className="mt-3 text-3xl font-semibold">Page introuvable</h1><p className="mt-3 text-sm text-[var(--muted)]">Cette page n’existe pas ou n’est plus accessible.</p><Link className="mt-6 inline-block font-semibold text-[var(--brand)]" href="/events">Retour aux événements</Link></div></main>; }
