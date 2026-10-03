import type { Metadata } from "next";
import { Container, PageHero, SectionTitle, CheckList, PrimaryLink, SecondaryLink } from "@/components/PublicUI";

export const metadata: Metadata = { title: "Formats d'événements | HappiGuest", description: "Des parcours HappiGuest adaptés aux réceptions privées, événements d'entreprise et cérémonies." };

const cases = [
  { label: "Célébrations privées", title: "Mariage, réception, anniversaire", text: "Gardez une invitation personnelle et un accueil attentif, même lorsque la liste comporte plusieurs familles ou catégories.", items: ["Invitations personnalisées", "Informations pratiques au même endroit", "Accueil organisé le jour J"], tone: "rose" },
  { label: "Entreprise", title: "Séminaire, conférence, soirée", text: "Préparez les participants et donnez à l'équipe terrain une liste claire pour fluidifier les arrivées.", items: ["Liste de participants structurée", "Réponses visibles avant l'événement", "Recherche rapide à l'accueil"], tone: "violet" },
  { label: "Institutionnel", title: "Cérémonie, gala, protocole", text: "Une base commune pour coordonner l'organisation, les invités et l'accueil dans un cadre exigeant.", items: ["Informations d'accès claires", "Catégories d'invités lisibles", "Validation des arrivées"], tone: "amber" },
  { label: "Collectif", title: "Association, communauté, réseau", text: "Un parcours simple à transmettre à des équipes permanentes comme à des bénévoles mobilisés pour l'occasion.", items: ["Prise en main directe", "Usage depuis un smartphone", "Une même liste pour l'équipe"], tone: "green" },
];

export default function ModelesPage() {
  return <main>
    <PageHero eyebrow="Formats d'événements" title="Un parcours adaptable à la réalité de votre réception." description="HappiGuest ne remplace pas votre organisation : il lui donne un fil conducteur commun, quel que soit le format de l'événement." />
    <section className="py-16 sm:py-24"><Container><SectionTitle eyebrow="Quelques configurations" title="Le même principe, des contextes différents." description="Chaque format peut s'appuyer sur les mêmes trois espaces, avec des informations et des règles adaptées à votre événement." /><div className="mt-10 grid gap-5 md:grid-cols-2">{cases.map((item) => <article key={item.title} className="rounded-2xl border border-slate-200 bg-white p-6 sm:p-8"><p className={`text-xs font-bold uppercase tracking-[.14em] ${item.tone === "green" ? "text-emerald-600" : item.tone === "amber" ? "text-amber-600" : item.tone === "rose" ? "text-rose-600" : "text-[#5a45fe]"}`}>{item.label}</p><h2 className="mt-5 text-2xl font-black tracking-tight text-slate-900">{item.title}</h2><p className="mt-3 text-sm leading-7 text-slate-600">{item.text}</p><div className="mt-6"><CheckList items={item.items} /></div></article>)}</div></Container></section>
    <section className="border-y border-slate-100 bg-slate-50 py-16 sm:py-24"><Container className="flex flex-col gap-6 sm:flex-row sm:items-center sm:justify-between"><div><p className="text-xs font-bold uppercase tracking-[.16em] text-[#5a45fe]">Votre contexte</p><h2 className="mt-3 text-3xl font-black tracking-tight text-[#171725]">Parlons de la façon dont vous accueillez.</h2></div><div className="flex flex-wrap gap-3"><PrimaryLink href="/contact">Échanger avec nous</PrimaryLink><SecondaryLink href="/solution">Voir la solution</SecondaryLink></div></Container></section>
  </main>;
}
