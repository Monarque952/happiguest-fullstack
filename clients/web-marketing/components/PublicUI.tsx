import type { ReactNode } from "react";
import Link from "next/link";
import { ArrowUpRight, Check, ExternalLink } from "lucide-react";

export function Container({ children, className = "" }: { children: ReactNode; className?: string }) {
  return <div className={`mx-auto w-full max-w-[1240px] px-5 sm:px-8 lg:px-12 ${className}`}>{children}</div>;
}

export function Eyebrow({ children, tone = "violet" }: { children: ReactNode; tone?: "violet" | "green" | "slate" }) {
  const tones = { violet: "bg-[#f1efff] text-[#5a45fe]", green: "bg-emerald-50 text-emerald-700", slate: "bg-slate-100 text-slate-600" };
  return <span className={`inline-flex items-center gap-2 rounded-full px-3 py-1 text-[10px] font-bold uppercase tracking-[.16em] ${tones[tone]}`}><span className="h-1.5 w-1.5 rounded-full bg-current" />{children}</span>;
}

export function PrimaryLink({ href, children, external = false, className = "" }: { href: string; children: ReactNode; external?: boolean; className?: string }) {
  return <a href={href} target={external ? "_blank" : undefined} rel={external ? "noopener noreferrer" : undefined} className={`inline-flex items-center justify-center gap-2 rounded-full bg-[#5a45fe] px-5 py-3 text-xs font-bold text-white shadow-lg shadow-[#5a45fe]/20 transition hover:-translate-y-0.5 hover:bg-[#4934e4] ${className}`}>{children}{external ? <ExternalLink className="h-3.5 w-3.5" /> : <ArrowUpRight className="h-3.5 w-3.5" />}</a>;
}

export function SecondaryLink({ href, children, external = false }: { href: string; children: ReactNode; external?: boolean }) {
  return <a href={href} target={external ? "_blank" : undefined} rel={external ? "noopener noreferrer" : undefined} className="inline-flex items-center justify-center gap-2 rounded-full border border-slate-200 bg-white px-5 py-3 text-xs font-bold text-slate-800 transition hover:-translate-y-0.5 hover:border-[#5a45fe]/30 hover:text-[#5a45fe]">{children}{external ? <ExternalLink className="h-3.5 w-3.5" /> : <ArrowUpRight className="h-3.5 w-3.5" />}</a>;
}

export function PageHero({ eyebrow, title, description, children, tone = "violet", aside }: { eyebrow: string; title: string; description: string; children?: ReactNode; tone?: "violet" | "green" | "slate"; aside?: ReactNode }) {
  return <section className="border-b border-slate-100 bg-gradient-to-b from-[#fafaff] to-white"><Container className="grid gap-12 py-16 md:grid-cols-[minmax(0,1fr)_minmax(320px,.72fr)] md:items-center md:py-24"><div className="max-w-3xl"><Eyebrow tone={tone}>{eyebrow}</Eyebrow><h1 className="mt-6 max-w-4xl text-4xl font-black leading-[1.02] tracking-[-.055em] text-[#171725] sm:text-5xl lg:text-6xl">{title}</h1><p className="mt-6 max-w-2xl text-base leading-8 text-slate-600 sm:text-lg">{description}</p>{children && <div className="mt-8 flex flex-wrap gap-3">{children}</div>}</div>{aside}</Container></section>;
}

export function SectionTitle({ eyebrow, title, description, align = "left" }: { eyebrow?: string; title: string; description?: string; align?: "left" | "center" }) {
  return <div className={`max-w-2xl ${align === "center" ? "mx-auto text-center" : ""}`}>{eyebrow && <Eyebrow>{eyebrow}</Eyebrow>}<h2 className="mt-4 text-3xl font-black leading-tight tracking-[-.045em] text-[#171725] sm:text-4xl">{title}</h2>{description && <p className="mt-4 text-sm leading-7 text-slate-600 sm:text-base">{description}</p>}</div>;
}

export function StepList({ steps }: { steps: { number: string; title: string; text: string }[] }) {
  return <div className="grid gap-0 overflow-hidden rounded-2xl border border-slate-200 bg-white md:grid-cols-3">{steps.map((step, index) => <div key={step.number} className={`p-6 sm:p-8 ${index > 0 ? "border-t border-slate-200 md:border-l md:border-t-0" : ""}`}><span className="font-mono text-sm font-bold text-[#5a45fe]">{step.number}</span><h3 className="mt-8 text-lg font-extrabold tracking-tight text-slate-900">{step.title}</h3><p className="mt-3 text-sm leading-7 text-slate-600">{step.text}</p></div>)}</div>;
}

export function PortalCard({ number, title, text, href, label, tone = "violet" }: { number: string; title: string; text: string; href: string; label: string; tone?: "violet" | "green" | "slate" }) {
  const accents = { violet: "text-[#5a45fe]", green: "text-emerald-600", slate: "text-slate-600" };
  return <article className="group rounded-2xl border border-slate-200 bg-white p-6 transition hover:-translate-y-1 hover:shadow-xl hover:shadow-slate-200/50 sm:p-8"><div className="flex items-center justify-between"><span className={`font-mono text-xs font-bold ${accents[tone]}`}>{number}</span><span className="h-2 w-2 rounded-full bg-current opacity-50" /></div><h3 className="mt-10 text-xl font-black tracking-tight text-slate-900">{title}</h3><p className="mt-3 min-h-20 text-sm leading-7 text-slate-600">{text}</p><a href={href} target="_blank" rel="noopener noreferrer" className={`mt-6 inline-flex items-center gap-2 text-xs font-bold ${accents[tone]}`}>{label}<ExternalLink className="h-3.5 w-3.5" /></a></article>;
}

export function CheckList({ items }: { items: string[] }) {
  return <ul className="space-y-3 text-sm text-slate-600">{items.map((item) => <li key={item} className="flex items-start gap-2.5"><Check className="mt-0.5 h-4 w-4 shrink-0 text-emerald-600" /><span>{item}</span></li>)}</ul>;
}

export function ProductPreview({ mode = "organizer" }: { mode?: "organizer" | "operations" | "guest" }) {
  const data = { organizer: { label: "ESPACE ORGANISATEUR", title: "Votre événement", rows: ["Fiche événement", "Invitations", "Suivi des réponses"], color: "#5a45fe" }, operations: { label: "ACCUEIL TERRAIN", title: "Présence des invités", rows: ["Rechercher un nom", "Vérifier le statut", "Valider l'entrée"], color: "#059669" }, guest: { label: "INVITATION HAPPIGUEST", title: "Votre invitation", rows: ["Date et lieu", "Confirmer ma présence", "Informations pratiques"], color: "#5a45fe" } }[mode];
  return <div className="relative overflow-hidden rounded-3xl border border-slate-200 bg-white p-4 shadow-2xl shadow-slate-200/60 sm:p-6"><div className="rounded-2xl bg-slate-50 p-4 sm:p-5"><div className="flex items-center justify-between border-b border-slate-200 pb-4"><div><span className="text-[9px] font-black tracking-[.16em] text-slate-400">{data.label}</span><h3 className="mt-1 text-base font-extrabold text-slate-900">{data.title}</h3></div><span className="h-3 w-3 rounded-full" style={{ backgroundColor: data.color }} /></div><div className="mt-5 space-y-3">{data.rows.map((row, index) => <div key={row} className="flex items-center justify-between rounded-xl border border-slate-200 bg-white p-3"><span className="text-xs font-semibold text-slate-700">{row}</span><span className={`text-[10px] font-bold ${index === 1 ? "text-emerald-600" : "text-slate-400"}`}>{index === 1 ? "Actif" : "Ouvrir"}</span></div>)}</div></div></div>;
}

export function InternalLink({ href, children }: { href: string; children: ReactNode }) { return <Link href={href} className="inline-flex items-center gap-2 text-xs font-bold text-[#5a45fe] hover:underline">{children}<ArrowUpRight className="h-3.5 w-3.5" /></Link>; }
