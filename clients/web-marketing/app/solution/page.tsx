import type { Metadata } from "next";
import { Container, PageHero, PortalCard, SectionTitle, StepList, PrimaryLink, SecondaryLink } from "@/components/PublicUI";

export const metadata: Metadata = {
  title: "La solution HappiGuest | Un parcours connecté",
  description: "Découvrez comment HappiGuest relie la préparation, l'invitation et l'accueil d'un même événement.",
};

export default function SolutionPage() {
  return (
    <main>
      <PageHero eyebrow="La solution" title="Un même événement, trois espaces qui se répondent." description="HappiGuest donne à chaque personne le bon outil au bon moment : l'organisateur prépare, l'invité répond et l'équipe d'accueil retrouve l'information sur le terrain.">
        <PrimaryLink href="/organisateur">Voir le parcours organisateur</PrimaryLink>
        <SecondaryLink href="/contact">Parler de votre événement</SecondaryLink>
      </PageHero>
      <section className="py-16 sm:py-24"><Container>
        <SectionTitle eyebrow="Les espaces HappiGuest" title="Une expérience distincte pour chaque rôle." description="Les interfaces sont séparées pour rester simples, tout en s'appuyant sur les mêmes informations d'événement. Chaque portail ouvre un usage précis." />
        <div className="mt-10 grid gap-5 lg:grid-cols-3">
          <PortalCard number="01 / PRÉPARER" title="Organisateur" text="Créez l'événement, préparez vos invitations et suivez les réponses depuis un espace dédié." href="https://guest.happinesskolwezi.com/organizer" label="Accéder à l'espace" />
          <PortalCard number="02 / ACCUEILLIR" title="Équipe terrain" text="Retrouvez un invité et validez son arrivée rapidement depuis un smartphone ou une tablette." href="https://guest.happinesskolwezi.com" label="Ouvrir l'accueil" tone="green" />
          <PortalCard number="03 / PARTICIPER" title="Invité" text="Consultez votre invitation et répondez directement depuis votre lien personnel." href="https://invite.happinesskolwezi.com" label="Voir l'espace invité" tone="slate" />
        </div>
      </Container></section>
      <section className="border-y border-slate-100 bg-slate-50 py-16 sm:py-24"><Container>
        <SectionTitle eyebrow="Le fil de l'événement" title="Une continuité simple, du premier envoi à l'arrivée." description="HappiGuest garde le parcours lisible pour les équipes comme pour les invités." />
        <div className="mt-10"><StepList steps={[{ number: "01", title: "Préparer", text: "L'organisateur renseigne l'événement et organise sa liste d'invités." }, { number: "02", title: "Inviter", text: "Chaque invité reçoit un accès personnel pour consulter les informations et répondre." }, { number: "03", title: "Accueillir", text: "Le jour J, l'équipe terrain retrouve la liste utile et valide les arrivées." }]} /></div>
      </Container></section>
    </main>
  );
}
