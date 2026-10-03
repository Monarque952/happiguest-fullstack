import type { Metadata } from "next";
import { Container, PageHero, SectionTitle, CheckList, PrimaryLink } from "@/components/PublicUI";

export const metadata: Metadata = { title: "Fonctionnalités | HappiGuest", description: "Les fonctions essentielles de HappiGuest pour préparer, inviter et accueillir." };

const groups = [
  { number: "01", title: "Préparer", text: "Le socle organisateur pour structurer un événement.", items: ["Fiche et informations de l'événement", "Liste d'invités associée à l'événement", "Accès individuels à transmettre"] },
  { number: "02", title: "Inviter", text: "Une invitation claire, consultable depuis un téléphone.", items: ["Lien personnel pour chaque invité", "Consultation des informations pratiques", "Réponse de présence ou d'empêchement"] },
  { number: "03", title: "Accueillir", text: "Les actions utiles aux équipes sur le terrain.", items: ["Recherche d'un invité", "Lecture du statut de l'invitation", "Validation de l'arrivée"] },
  { number: "04", title: "Suivre", text: "Une lecture commune de l'avancement de l'événement.", items: ["Réponses visibles côté organisateur", "Liste exploitable par l'accueil", "Continuité entre préparation et jour J"] },
];

export default function FonctionnalitesPage() {
  return <main>
    <PageHero eyebrow="Fonctionnalités V1" title="Le nécessaire pour qu'un événement reste lisible à chaque étape." description="HappiGuest se concentre sur les gestes qui font avancer un événement : préparer la liste, inviter les bonnes personnes, puis les accueillir avec la bonne information." />
    <section className="py-16 sm:py-24"><Container><SectionTitle eyebrow="Le périmètre actuel" title="Une V1 volontairement centrée sur le parcours réel." description="Les fonctionnalités sont regroupées par moment d'usage afin de rendre le produit compréhensible avant même sa prise en main." /><div className="mt-10 grid gap-5 md:grid-cols-2">{groups.map((group) => <article key={group.number} className="rounded-2xl border border-slate-200 bg-white p-6 sm:p-8"><span className="font-mono text-sm font-bold text-[#5a45fe]">{group.number}</span><h2 className="mt-8 text-2xl font-black tracking-tight text-slate-900">{group.title}</h2><p className="mt-3 text-sm leading-7 text-slate-600">{group.text}</p><div className="mt-6"><CheckList items={group.items} /></div></article>)}</div></Container></section>
    <section className="border-y border-slate-100 bg-slate-50 py-16 sm:py-24"><Container className="flex flex-col gap-6 sm:flex-row sm:items-center sm:justify-between"><div><p className="text-xs font-bold uppercase tracking-[.16em] text-[#5a45fe]">Voir le produit</p><h2 className="mt-3 text-3xl font-black tracking-tight text-[#171725]">Chaque fonctionnalité trouve sa place dans un portail.</h2></div><PrimaryLink href="/solution">Explorer les portails</PrimaryLink></Container></section>
  </main>;
}
