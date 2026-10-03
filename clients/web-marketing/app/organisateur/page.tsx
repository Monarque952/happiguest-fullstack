import type { Metadata } from "next";
import { Container, PageHero, ProductPreview, SectionTitle, StepList, CheckList, PrimaryLink, SecondaryLink } from "@/components/PublicUI";

export const metadata: Metadata = { title: "Espace organisateur | HappiGuest", description: "Préparez votre événement et suivez vos invités avec l'espace organisateur HappiGuest." };

export default function OrganisateurPage() {
  return <main>
    <PageHero eyebrow="Espace organisateur" title="Préparez votre événement avec une vue claire sur l&apos;essentiel." description="L&apos;espace organisateur rassemble la fiche de l&apos;événement, les invitations et le suivi des réponses dans un parcours simple à prendre en main." aside={<ProductPreview mode="organizer" />}>
      <PrimaryLink href="https://guest.happinesskolwezi.com/organizer" external>Ouvrir l&apos;espace organisateur</PrimaryLink><SecondaryLink href="/solution">Comprendre le parcours</SecondaryLink>
    </PageHero>
    <section className="py-16 sm:py-24"><Container><SectionTitle eyebrow="Le parcours" title="Tout préparer sans changer d'outil." /><div className="mt-10"><StepList steps={[{ number: "01", title: "Créer", text: "Renseignez les informations utiles de l'événement et préparez son cadre." }, { number: "02", title: "Inviter", text: "Associez les personnes à l'événement et partagez leur accès personnel." }, { number: "03", title: "Suivre", text: "Consultez les réponses pour organiser sereinement l'accueil." }]} /></div></Container></section>
    <section className="border-y border-slate-100 bg-slate-50 py-16 sm:py-24"><Container className="grid gap-10 lg:grid-cols-[.9fr_1.1fr] lg:items-center"><SectionTitle eyebrow="Ce que vous retrouvez" title="Une base de préparation lisible pour toute l&apos;équipe." description="L&apos;objectif est de réduire les manipulations et de garder les informations importantes au même endroit." /><div className="rounded-2xl border border-slate-200 bg-white p-6 sm:p-8"><CheckList items={["Une fiche événement claire et partageable", "Une liste d'invités associée à l'événement", "Le suivi des réponses reçues", "Une continuité avec l'accueil le jour J"]} /></div></Container></section>
    <section className="py-16 sm:py-24"><Container className="rounded-3xl bg-[#171725] px-6 py-10 text-white sm:px-12 sm:py-14"><p className="text-xs font-bold uppercase tracking-[.16em] text-[#a59bff]">Commencer</p><h2 className="mt-4 max-w-2xl text-3xl font-black tracking-tight sm:text-4xl">Votre événement est prêt à être organisé.</h2><p className="mt-4 max-w-xl text-sm leading-7 text-slate-300">Ouvrez l&apos;espace organisateur pour préparer un événement ou demandez-nous un accompagnement.</p><div className="mt-8 flex flex-wrap gap-3"><PrimaryLink href="https://guest.happinesskolwezi.com/organizer" external>Accéder à l&apos;espace</PrimaryLink><SecondaryLink href="/contact">Nous contacter</SecondaryLink></div></Container></section>
  </main>;
}
