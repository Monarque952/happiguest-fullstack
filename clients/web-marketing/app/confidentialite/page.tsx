import type { Metadata } from 'next';
import Link from 'next/link';
import { siteConfig } from '@/lib/portals';
import { createPageMetadata } from '@/lib/seo';

export const metadata: Metadata = createPageMetadata({
  title: 'Politique de confidentialité | HappiGuest',
  description: 'Informations relatives au traitement et à la protection des données des organisateurs et des invités sur HappiGuest.',
  path: '/confidentialite',
});

export default function ConfidentialitePage() {
  return (
    <main className="w-full py-12 md:py-20 bg-white">
      <div className="mx-auto w-full max-w-4xl px-4 sm:px-6 lg:px-8 2xl:px-12 space-y-8">

        <div className="space-y-3">
          <div className="flex items-center gap-2 text-xs font-semibold text-[#5a45fe] uppercase tracking-wider">
            <span>DOCUMENTATION JURIDIQUE</span>
            <span aria-hidden="true" className="text-gray-300">·</span>
            <span className="text-gray-500 font-normal">Protection des données</span>
          </div>

          <h1 className="text-3xl sm:text-4xl font-extrabold text-gray-900">
            Politique de Confidentialité
          </h1>

          <p className="text-xs text-gray-400 font-mono">
            Dernière mise à jour : {new Date().getFullYear()} · Applicable à l&apos;écosystème HappiGuest ({siteConfig.domain}).
          </p>
        </div>

        <div className="space-y-6 text-sm text-gray-600 leading-relaxed border-t border-gray-200 pt-6">
          <section className="space-y-2">
            <h2 className="text-lg font-bold text-gray-900">1. Nature des données traitées</h2>
            <p>
              Dans le cadre de l&apos;organisation d&apos;événements, HappiGuest traite exclusivement les données nécessaires au bon déroulement de l&apos;accueil :
            </p>
            <ul className="list-disc list-inside space-y-1 pl-2 text-gray-700">
              <li>Pour les organisateurs : nom, coordonnées professionnelles, données de gestion de l&apos;événement.</li>
              <li>Pour les invités : nom, prénom, numéro de contact ou adresse e-mail transmise par l&apos;organisateur, statut de confirmation RSVP et horodatage de l&apos;émargement à l&apos;entrée.</li>
            </ul>
          </section>

          <section className="space-y-2">
            <h2 className="text-lg font-bold text-gray-900">2. Finalité du traitement</h2>
            <p>
              Ces données sont utilisées uniquement pour :
            </p>
            <ul className="list-disc list-inside space-y-1 pl-2 text-gray-700">
              <li>Permettre aux invités d&apos;accéder à leur invitation et de confirmer leur présence.</li>
              <li>Permettre aux équipes d&apos;accueil d&apos;émarger les convives à l&apos;entrée de la salle ou du site à Kolwezi.</li>
              <li>Permettre aux organisateurs de disposer d&apos;un état précis des présences.</li>
            </ul>
          </section>

          <section className="space-y-2">
            <h2 className="text-lg font-bold text-gray-900">3. Non-commercialisation des données</h2>
            <p>
              HappiGuest ne vend, ne loue et ne cède aucune donnée personnelle à des tiers à des fins publicitaires. Les listes d&apos;invités restent la propriété exclusive de l&apos;organisateur qui les a enregistrées.
            </p>
          </section>

          <section className="space-y-2">
            <h2 className="text-lg font-bold text-gray-900">4. Sécurité & hébergement</h2>
            <p>
              Les flux de données entre les navigateurs (organisateurs, invités, équipes d&apos;accueil) et les serveurs sont chiffrés selon les standards HTTPS / TLS en vigueur.
            </p>
          </section>

          <section className="space-y-2">
            <h2 className="text-lg font-bold text-gray-900">5. Contact relatif aux données</h2>
            <p>
              Pour toute question concernant vos données ou pour demander la suppression d&apos;une information, vous pouvez contacter notre équipe à l&apos;adresse : <strong className="text-gray-900">{siteConfig.contactEmail}</strong>.
            </p>
          </section>
        </div>

        <div className="pt-8 border-t border-gray-200 flex items-center justify-between text-xs">
          <Link href="/conditions" className="text-[#5a45fe] hover:underline">
            Voir les Conditions Générales d&apos;Utilisation →
          </Link>
          <Link href="/" className="text-gray-500 hover:text-gray-900">
            Retour à l&apos;accueil
          </Link>
        </div>

      </div>
    </main>
  );
}
