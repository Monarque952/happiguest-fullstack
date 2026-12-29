"use client";

import Link from "next/link";
import Image from "next/image";
import { usePathname, useRouter } from "next/navigation";
import { CalendarDays, ChevronRight, LogOut, Menu, UserCircle, X } from "lucide-react";
import { useEffect, useState } from "react";
import { Button } from "@/components/ui/button";
import { cn } from "@/lib/utils";
import { appPath } from "@/lib/runtime";
import { getOrganizerAccountNavItems, getOrganizerNavItems, isOrganizerNavItemActive } from "./organizer-navigation";
import { getOrganizerLayoutClasses } from "./organizer-layout";

export function OrganizerShell({ children, eventId, eventName }: { children: React.ReactNode; eventId: string; eventName: string }) {
  const pathname = usePathname();
  const router = useRouter();
  const [open, setOpen] = useState(false);
  const items = getOrganizerNavItems(eventId);
  const layout = getOrganizerLayoutClasses();

  useEffect(() => {
    if (!open) return;
    const closeOnEscape = (event: KeyboardEvent) => { if (event.key === "Escape") setOpen(false); };
    window.addEventListener("keydown", closeOnEscape);
    return () => window.removeEventListener("keydown", closeOnEscape);
  }, [open]);

  async function logout() {
    await fetch(appPath("/api/auth/logout"), { method: "POST" });
    router.replace("/login");
  }

  return <div className="min-h-screen bg-[var(--background)]">
    <a className="hg-skip-link" href="#main-content">Aller au contenu principal</a>
    <header className="sticky top-0 z-40 border-b border-[var(--line)] bg-white/95 backdrop-blur">
      <div className={layout.headerInner}>
        <div className="flex min-w-0 items-center gap-3">
          <button className="grid size-10 shrink-0 place-items-center rounded-lg text-[var(--brand)] hover:bg-[var(--hg-brand-soft)] focus-visible:bg-[var(--hg-brand-soft)] md:hidden" aria-label={open ? "Fermer le menu" : "Ouvrir le menu"} aria-expanded={open} aria-controls="organizer-navigation" onClick={() => setOpen((current) => !current)}>
            {open ? <X size={20} /> : <Menu size={20} />}
          </button>
          <Link href={`/events/${eventId}`} className="flex shrink-0 items-center gap-2 text-base font-bold tracking-tight text-[var(--brand-strong)]"><Image src={appPath("/icon.svg")} alt="" width={28} height={28} className="size-7" />HappiGuest</Link>
          <span className="hidden text-[var(--hg-line)] sm:inline">/</span>
          <span className="hidden min-w-0 truncate text-sm text-[var(--muted)] sm:inline">{eventName}</span>
        </div>
        <div className="flex shrink-0 items-center gap-1 sm:gap-2">
          <Link href="/profile" className="inline-flex items-center gap-2 rounded-lg px-3 py-2 text-sm font-medium text-[var(--muted)] hover:bg-[var(--hg-brand-soft)] hover:text-[var(--foreground)] focus-visible:bg-[var(--hg-brand-soft)]"><UserCircle size={17} /><span className="hidden sm:inline">Mon profil</span></Link>
          <Button variant="ghost" size="sm" onClick={logout} aria-label="Déconnexion"><LogOut size={16} /><span className="hidden sm:inline">Déconnexion</span></Button>
        </div>
      </div>
    </header>

    <div className={layout.frame}>
      {open && <button className="fixed inset-0 z-20 bg-[var(--hg-ink)]/25 md:hidden" aria-label="Fermer le menu" onClick={() => setOpen(false)} />}
      <aside id="organizer-navigation" className={cn("z-30 border-r border-[var(--line)] bg-white md:sticky md:top-16 md:flex md:h-[calc(100vh-4rem)] md:w-72 md:shrink-0 md:flex-col md:overflow-y-auto", open ? "fixed inset-y-16 left-0 flex w-[min(86vw,20rem)] flex-col shadow-xl md:static md:w-72 md:shadow-none" : "hidden md:flex")}>
        <div className="border-b border-[var(--line)] px-5 py-5">
          <p className="text-[11px] font-bold uppercase tracking-[0.18em] text-[var(--accent)]">Événement courant</p>
          <p className="mt-2 truncate font-semibold text-[var(--foreground)]">{eventName}</p>
          <Link href="/events" onClick={() => setOpen(false)} className="mt-3 inline-flex items-center gap-1 text-sm font-medium text-[var(--brand)] hover:text-[var(--brand-strong)]"><CalendarDays size={15} /> Changer d’événement <ChevronRight size={14} /></Link>
        </div>
        <nav className="flex flex-1 flex-col gap-1 p-4" aria-label="Navigation événement">
          <p className="px-3 pb-2 text-[11px] font-bold uppercase tracking-[0.16em] text-[var(--muted)]">Piloter l’événement</p>
          {items.map((item) => {
            const active = isOrganizerNavItemActive(item, pathname);
            const Icon = item.icon;
            return <Link key={item.href} href={item.href} aria-current={active ? "page" : undefined} onClick={() => setOpen(false)} className={cn("group flex items-start gap-3 rounded-xl px-3 py-3 transition-colors focus-visible:outline-offset-2", active ? "bg-[var(--brand)] text-white" : "text-[var(--muted)] hover:bg-[var(--hg-brand-soft)] hover:text-[var(--foreground)]")}>
              <Icon size={19} className={cn("mt-0.5 shrink-0", active ? "text-white" : "text-[var(--brand)]")} />
              <span className="min-w-0"><span className="block text-sm font-semibold">{item.label}</span><span className={cn("mt-0.5 block text-xs", active ? "text-white/75" : "text-[var(--muted)]")}>{item.description}</span></span>
            </Link>;
          })}
        </nav>
        <div className="border-t border-[var(--line)] p-4 md:hidden">
          <Link href="/profile" onClick={() => setOpen(false)} className="flex items-center gap-3 rounded-xl px-3 py-3 text-sm font-medium text-[var(--muted)] hover:bg-[var(--hg-brand-soft)] hover:text-[var(--foreground)]"><UserCircle size={18} /> Mon profil</Link>
          <button onClick={logout} className="mt-1 flex w-full items-center gap-3 rounded-xl px-3 py-3 text-left text-sm font-medium text-[var(--muted)] hover:bg-[var(--hg-brand-soft)] hover:text-[var(--foreground)]"><LogOut size={18} /> Déconnexion</button>
        </div>
      </aside>
      <main id="main-content" tabIndex={-1} className={`${layout.content} outline-none`}><div className="fade-in">{children}</div></main>
    </div>
  </div>;
}

export function OrganizerAccountShell({ children }: { children: React.ReactNode }) {
  const pathname = usePathname();
  const router = useRouter();
  const [open, setOpen] = useState(false);
  const items = getOrganizerAccountNavItems();
  const layout = getOrganizerLayoutClasses();

  useEffect(() => {
    if (!open) return;
    const closeOnEscape = (event: KeyboardEvent) => { if (event.key === "Escape") setOpen(false); };
    window.addEventListener("keydown", closeOnEscape);
    return () => window.removeEventListener("keydown", closeOnEscape);
  }, [open]);

  async function logout() {
    await fetch(appPath("/api/auth/logout"), { method: "POST" });
    router.replace("/login");
  }

  return <div className="min-h-screen bg-[var(--background)]">
    <a className="hg-skip-link" href="#main-content">Aller au contenu principal</a>
    <header className="sticky top-0 z-40 border-b border-[var(--line)] bg-white/95 backdrop-blur">
      <div className={layout.headerInner}>
        <div className="flex items-center gap-3">
          <button className="grid size-10 place-items-center rounded-lg text-[var(--brand)] hover:bg-[var(--hg-brand-soft)] md:hidden" aria-label={open ? "Fermer le menu" : "Ouvrir le menu"} aria-expanded={open} aria-controls="organizer-account-navigation" onClick={() => setOpen((current) => !current)}>{open ? <X size={20} /> : <Menu size={20} />}</button>
          <Link href="/events" className="flex items-center gap-2 text-base font-bold tracking-tight text-[var(--brand-strong)]"><Image src={appPath("/icon.svg")} alt="" width={28} height={28} className="size-7" />HappiGuest</Link>
          <span className="hidden text-sm text-[var(--muted)] sm:inline">Espace organisateur</span>
        </div>
        <div className="flex items-center gap-1 sm:gap-2"><Link href="/profile" className="inline-flex items-center gap-2 rounded-lg px-3 py-2 text-sm font-medium text-[var(--muted)] hover:bg-[var(--hg-brand-soft)] hover:text-[var(--foreground)]"><UserCircle size={17} /><span className="hidden sm:inline">Mon profil</span></Link><Button variant="ghost" size="sm" onClick={logout} aria-label="Déconnexion"><LogOut size={16} /><span className="hidden sm:inline">Déconnexion</span></Button></div>
      </div>
    </header>
    <div className={layout.frame}>
       {open && <button className="fixed inset-0 z-20 bg-[var(--hg-ink)]/25 md:hidden" aria-label="Fermer le menu" onClick={() => setOpen(false)} />}
      <aside id="organizer-account-navigation" className={cn("z-30 border-r border-[var(--line)] bg-white md:sticky md:top-16 md:flex md:h-[calc(100vh-4rem)] md:w-72 md:shrink-0 md:flex-col", open ? "fixed inset-y-16 left-0 flex w-[min(86vw,20rem)] flex-col shadow-xl md:static md:w-72 md:shadow-none" : "hidden md:flex")}>
        <div className="border-b border-[var(--line)] px-5 py-5"><p className="text-[11px] font-bold uppercase tracking-[0.18em] text-[var(--accent)]">HappiGuest</p><p className="mt-2 font-semibold">Espace organisateur</p><p className="mt-1 text-sm leading-6 text-[var(--muted)]">Préparez et suivez vos événements depuis un espace unique.</p></div>
        <nav className="flex flex-1 flex-col gap-1 p-4" aria-label="Navigation du compte">
           {items.map((item) => { const active = isOrganizerNavItemActive(item, pathname); const Icon = item.icon; return <Link key={item.href} href={item.href} aria-current={active ? "page" : undefined} onClick={() => setOpen(false)} className={cn("group flex items-start gap-3 rounded-xl px-3 py-3", active ? "bg-[var(--brand)] text-white" : "text-[var(--muted)] hover:bg-[var(--hg-brand-soft)] hover:text-[var(--foreground)]")}><Icon size={19} className={cn("mt-0.5 shrink-0", active ? "text-white" : "text-[var(--brand)]")} /><span><span className="block text-sm font-semibold">{item.label}</span><span className={cn("mt-0.5 block text-xs", active ? "text-white/75" : "text-[var(--muted)]")}>{item.description}</span></span></Link>; })}
        </nav>
         <div className="border-t border-[var(--line)] p-4 md:hidden"><button onClick={logout} className="flex w-full items-center gap-3 rounded-xl px-3 py-3 text-left text-sm font-medium text-[var(--muted)] hover:bg-[var(--hg-brand-soft)] hover:text-[var(--foreground)]"><LogOut size={18} /> Déconnexion</button></div>
      </aside>
      <main id="main-content" tabIndex={-1} className={`${layout.content} outline-none`}><div className="fade-in">{children}</div></main>
    </div>
  </div>;
}

export function Metric({ label, value, detail }: { label: string; value: number | string; detail: string }) { return <div className="border-t-2 border-[var(--brand)] py-5"><p className="text-xs font-bold uppercase tracking-[0.12em] text-[var(--muted)]">{label}</p><p className="mt-3 text-3xl font-semibold tracking-tight">{value}</p><p className="mt-1 text-sm text-[var(--muted)]">{detail}</p></div>; }

export function EmptyState({ icon = <UserCircle size={22} />, title, description }: { icon?: React.ReactNode; title: string; description: string }) { return <div className="grid min-h-56 place-content-center border-y border-[var(--line)] px-4 py-12 text-center"><div className="mx-auto mb-4 grid size-11 place-items-center rounded-full bg-[var(--hg-brand-soft)] text-[var(--brand)]">{icon}</div><h2 className="font-semibold">{title}</h2><p className="mx-auto mt-2 max-w-md text-sm leading-6 text-[var(--muted)]">{description}</p></div>; }
