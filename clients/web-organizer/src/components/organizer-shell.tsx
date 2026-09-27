"use client";

import Link from "next/link";
import { usePathname, useRouter } from "next/navigation";
import { ClipboardList, LogOut, Menu, ScrollText, UsersRound } from "lucide-react";
import { useState } from "react";
import { Button } from "@/components/ui/button";
import { cn } from "@/lib/utils";
import { appPath } from "@/lib/runtime";

export function OrganizerShell({ children, eventId, eventName }: { children: React.ReactNode; eventId: string; eventName: string }) {
  const pathname = usePathname(); const router = useRouter(); const [open, setOpen] = useState(false);
  const items = [{ href: `/events/${eventId}`, label: "Vue d’ensemble" }, { href: `/events/${eventId}/invitations`, label: "Invitations" }, { href: `/events/${eventId}/tables`, label: "Tables" }, { href: `/events/${eventId}/history`, label: "Historique", icon: ClipboardList }, { href: `/events/${eventId}/audit`, label: "Audit", icon: ScrollText }, { href: `/events/${eventId}/team`, label: "Équipe" }, { href: `/events/${eventId}/settings`, label: "Paramètres" }];
  async function logout() { await fetch(appPath("/api/auth/logout"), { method: "POST" }); router.replace("/login"); }
  return <div className="min-h-screen bg-[var(--background)]">
    <header className="border-b border-[var(--line)] bg-white"><div className="mx-auto flex min-h-16 max-w-[1440px] items-center justify-between gap-4 px-5 sm:px-8"><div className="flex items-center gap-3"><button className="rounded-md p-2 hover:bg-slate-100 md:hidden" aria-label="Ouvrir le menu" onClick={() => setOpen(!open)}><Menu size={20} /></button><Link href={`/events/${eventId}`} className="font-semibold tracking-tight">HappiGuest</Link><span className="hidden text-slate-300 sm:inline">/</span><span className="hidden max-w-56 truncate text-sm text-[var(--muted)] sm:inline">{eventName}</span></div><div className="flex items-center gap-2"><Link href="/profile" className="hidden text-sm text-[var(--muted)] hover:text-[var(--foreground)] sm:inline">Mon profil</Link><Button variant="ghost" size="sm" onClick={logout}><LogOut size={16} /> <span className="hidden sm:inline">Déconnexion</span></Button></div></div></header>
    <div className="mx-auto flex max-w-[1440px] md:min-h-[calc(100vh-4rem)]"><aside className={cn("border-r border-[var(--line)] bg-white md:block md:w-56 md:shrink-0", open ? "block w-full" : "hidden")}><nav className="flex flex-col gap-1 p-4" aria-label="Navigation événement">{items.map((item) => <Link key={item.href} href={item.href} onClick={() => setOpen(false)} className={cn("rounded-md px-3 py-2.5 text-sm", pathname === item.href ? "bg-slate-100 font-semibold text-[var(--brand-strong)]" : "text-[var(--muted)] hover:bg-slate-50 hover:text-[var(--foreground)]")}>{item.icon && <item.icon size={15} className="mr-2 inline" />}{item.label}</Link>)}<Link href="/events" className="mt-5 border-t border-[var(--line)] px-3 py-4 text-sm text-[var(--muted)] hover:text-[var(--foreground)]">Changer d’événement</Link></nav></aside><main className="min-w-0 flex-1 px-5 py-7 sm:px-8 lg:px-10"><div className="fade-in">{children}</div></main></div>
  </div>;
}

export function Metric({ label, value, detail }: { label: string; value: number | string; detail: string }) { return <div className="border-t-2 border-[var(--brand)] py-5"><p className="text-xs font-bold uppercase tracking-[0.12em] text-[var(--muted)]">{label}</p><p className="mt-3 text-3xl font-semibold tracking-tight">{value}</p><p className="mt-1 text-sm text-[var(--muted)]">{detail}</p></div>; }

export function EmptyState({ icon = <UsersRound size={22} />, title, description }: { icon?: React.ReactNode; title: string; description: string }) { return <div className="border-y border-[var(--line)] py-12 text-center"><div className="mx-auto mb-4 grid size-11 place-items-center rounded-full bg-slate-100 text-[var(--brand)]">{icon}</div><h2 className="font-semibold">{title}</h2><p className="mx-auto mt-2 max-w-md text-sm leading-6 text-[var(--muted)]">{description}</p></div>; }
