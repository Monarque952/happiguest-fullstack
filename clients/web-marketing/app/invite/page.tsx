import type { Metadata } from "next";
import { Container, PageHero, ProductPreview, SectionTitle, StepList, CheckList, PrimaryLink, SecondaryLink } from "@/components/PublicUI";

export const metadata: Metadata = { title: "Espace invité | HappiGuest", description: "Une invitation numérique simple à consulter et à confirmer depuis son téléphone." };

export default function InvitePage() {
  return <main>
    <PageHero eyebrow="Espace invité" title="Votre invitation, au même endroit que toutes les informations utiles." description="L&apos;invité ouvre son lien personnel, consulte les détails de l&apos;événement et indique simplement s&apos;il sera présent." aside={<ProductPreview mode="guest" />}>
      <PrimaryLink href="https://invite.happinesskolwezi.com" external>Ouvrir l&apos;espace invité</PrimaryLink><SecondaryLink href="/contact">Organiser un événement</SecondaryLink>
    </PageHero>
    <section className="py-16 sm:py-24"><Container><SectionTitle eyebrow="Côté invité" title="Répondre en quelques instants, sans formation." /><div className="mt-10"><StepList steps={[{ number: "01", title: "Ouvrir", text: "Utilisez le lien reçu dans votre invitation depuis votre téléphone." }, { number: "02", title: "Consulter", text: "Retrouvez la date, le lieu et les informations pratiques de l'événement." }, { number: "03", title: "Répondre", text: "Confirmez votre présence ou indiquez que vous ne pourrez pas venir." }]} /></div></Container></section>
    <section className="border-y border-slate-100 bg-slate-50 py-16 sm:py-24"><Container className="grid gap-10 lg:grid-cols-[.9fr_1.1fr] lg:items-center"><SectionTitle eyebrow="Une expérience directe" title="Pas de compte complexe à créer." description="L&apos;invitation est conçue pour être utilisée depuis le lien personnel transmis par l&apos;organisateur, avec les informations nécessaires au bon moment." /><div className="rounded-2xl border border-slate-200 bg-white p-6 sm:p-8"><CheckList items={["Un accès personnel transmis par l'organisateur", "Les informations de l'événement réunies au même endroit", "Une réponse RSVP claire", "Une consultation adaptée au smartphone"]} /></div></Container></section>
    <section className="py-16 sm:py-24"><Container className="rounded-3xl bg-[#171725] px-6 py-10 text-white sm:px-12 sm:py-14"><p className="text-xs font-bold uppercase tracking-[.16em] text-[#a59bff]">Invitation HappiGuest</p><h2 className="mt-4 max-w-2xl text-3xl font-black tracking-tight sm:text-4xl">Tout commence avec un lien personnel.</h2><p className="mt-4 max-w-xl text-sm leading-7 text-slate-300">Vous avez reçu une invitation ? Ouvrez le lien partagé par l&apos;organisateur pour retrouver votre événement.</p><div className="mt-8 flex flex-wrap gap-3"><PrimaryLink href="https://invite.happinesskolwezi.com" external>Ouvrir une invitation</PrimaryLink><SecondaryLink href="/contact">Nous contacter</SecondaryLink></div></Container></section>
  </main>;
}
