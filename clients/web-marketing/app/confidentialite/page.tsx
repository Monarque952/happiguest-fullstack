import type { Metadata } from 'next';
import Link from 'next/link';
import { ShieldCheck, Info } from 'lucide-react';
import { siteConfig } from '@/lib/portals';

export const metadata: Metadata = {
  title: 'Politique de Confidentialité | HappiGuest',
  description: 'Informations relatives au traitement et à la protection des données des organisateurs et des invités sur HappiGuest.',
};

export default function ConfidentialitePage() {
  return (
    <main className="w-full py-12 md:py-20">
      <div className="w-full px-4 sm:px-8 lg:px-12 xl:px-16 2xl:px-20 max-w-4xl space-y-8">
        
        <div className="space-y-3">
          <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-[#f2efff] text-xs font-bold text-[#5a45fe]">
            <span>DOCUMENTATION JURIDIQUE</span>
          </div>

          <h1 className="text-3xl sm:text-4xl font-extrabold text-[#171725]">
            Politique de Confidentialité & Données
          </h1>

          <p className="text-sm text-gray-500">
            Dernière mise à jour : {new Date().getFullYear()} · Applicable à l&apos;écosystème HappiGuest ({siteConfig.domain}).
          </p>
        </div>

        {/* Legal Disclaimer Box */}
        <div className="p-4 rounded-2xl bg-amber-50 border border-amber-200 text-xs text-amber-900 flex items-start gap-3">
          <Info className="w-5 h-5 text-amber-600 shrink-0 mt-0.5" />
          <div className="space-y-1">
            <strong className="font-semibold block">Mention d&apos;information légale :</strong>
            <span>
              Ce document décrit les principes de traitement des données au sein de la plateforme HappiGuest. Il a vocation à être complété par les mentions officielles de l&apos;entité juridique exploitante enregistrée en République Démocratique du Congo.
            </span>
          </div>
        </div>

        <div className="space-y-6 text-sm text-[#444655] leading-relaxed">
          <section className="space-y-2">
            <h2 className="text-lg font-bold text-gray-900">1. Nature des données traitées</h2>
            <p>
              Dans le cadre de l&apos;organisation d&apos;événements, HappiGuest traite exclusivement les données nécessaires au bon déroulement de l&apos;accueil :
            </p>
            <ul className="list-disc list-inside space-y-1 pl-2">
              <li>Pour les organisateurs : nom, coordonnées professionnelles, données de gestion de l&apos;événement.</li>
              <li>Pour les invités : nom, prénom, numéro de contact ou adresse e-mail transmise par l&apos;organisateur, statut de confirmation RSVP et horodatage de l&apos;émargement à l&apos;entrée.</li>
            </ul>
          </section>

          <section className="space-y-2">
            <h2 className="text-lg font-bold text-gray-900">2. Finalité du traitement</h2>
            <p>
              Ces données sont utilisées uniquement pour :
            </p>
            <ul className="list-disc list-inside space-y-1 pl-2">
              <li>Permettre aux invités d&apos;accéder à leur invitation et de confirmer leur présence.</li>
              <li>Permettre aux équipes d&apos;accueil d&apos;émarger les convives à l&apos;entrée de la salle ou du site.</li>
              <li>Permettre à l&apos;organisateur de connaître la jauge de présence et d&apos;organiser le protocole.</li>
            </ul>
            <p>
              HappiGuest ne commercialise aucune donnée personnelle ni aucune liste d&apos;invités à des tiers.
            </p>
          </section>

          <section className="space-y-2">
            <h2 className="text-lg font-bold text-gray-900">3. Conservation des données</h2>
            <p>
              Les données relatives à un événement sont conservées pendant la durée de préparation et de déroulement de la réception, puis archivées ou supprimées selon les consignes de l&apos;organisateur responsable.
            </p>
          </section>

          <section className="space-y-2">
            <h2 className="text-lg font-bold text-gray-900">4. Droits des personnes</h2>
            <p>
              Tout invité ou organisateur dispose d&apos;un droit d&apos;accès, de rectification et d&apos;effacement des données le concernant. Pour toute demande relative à la protection de vos données, contactez notre équipe via notre page de contact ou l&apos;adresse officielle de l&apos;exploitant.
            </p>
          </section>
        </div>

        <div className="pt-6 border-t border-gray-100 flex items-center justify-between">
          <Link href="/conditions" className="text-xs font-semibold text-[#5a45fe] hover:underline">
            Consulter les conditions d&apos;utilisation →
          </Link>
          <Link href="/" className="text-xs text-gray-500 hover:text-gray-900">
            Retour à l&apos;accueil
          </Link>
        </div>

      </div>
    </main>
  );
}
