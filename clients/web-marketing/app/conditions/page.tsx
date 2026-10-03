import type { Metadata } from 'next';
import Link from 'next/link';
import { siteConfig } from '@/lib/portals';
import { createPageMetadata } from '@/lib/seo';

export const metadata: Metadata = createPageMetadata({
  title: 'Conditions d\'utilisation | HappiGuest',
  description: 'Conditions générales d\'utilisation des portails organisateur, accueil terrain et invité de HappiGuest.',
  path: '/conditions',
});

export default function ConditionsPage() {
  return (
    <main className="w-full py-12 md:py-20 bg-white">
      <div className="mx-auto w-full max-w-4xl px-4 sm:px-6 lg:px-8 2xl:px-12 space-y-8">

        <div className="space-y-3">
          <div className="flex items-center gap-2 text-xs font-semibold text-[#5a45fe] uppercase tracking-wider">
            <span>DOCUMENTATION JURIDIQUE</span>
            <span aria-hidden="true" className="text-gray-300">·</span>
            <span className="text-gray-500 font-normal">Conditions d&apos;utilisation</span>
          </div>

          <h1 className="text-3xl sm:text-4xl font-extrabold text-gray-900">
            Conditions d&apos;Utilisation
          </h1>

          <p className="text-xs text-gray-400 font-mono">
            Dernière mise à jour : {new Date().getFullYear()} · Applicable à l&apos;ensemble des portails HappiGuest ({siteConfig.domain}).
          </p>
        </div>

        <div className="space-y-6 text-sm text-gray-600 leading-relaxed border-t border-gray-200 pt-6">
          <section className="space-y-2">
            <h2 className="text-lg font-bold text-gray-900">1. Objet du service</h2>
            <p>
              HappiGuest est une solution logicielle de gestion événementielle. Sa version actuelle relie plusieurs espaces d&apos;interaction autour d&apos;un même événement :
            </p>
            <ul className="list-disc list-inside space-y-1 pl-2 text-gray-700">
              <li>L&apos;Espace Organisateur : réservé aux organisateurs mandatés pour préparer les événements et gérer les convives.</li>
              <li>Le Portail Accueil & Opérations : réservé aux équipes terrain chargées du pointage et de l&apos;accueil des invités.</li>
              <li>Le Portail Invité : mis à disposition des personnes invitées pour consulter leurs invitations et confirmer leur présence.</li>
            </ul>
          </section>

          <section className="space-y-2">
            <h2 className="text-lg font-bold text-gray-900">2. Responsabilité de l&apos;organisateur</h2>
            <p>
              L&apos;organisateur est seul responsable de l&apos;exactitude des invitations et des coordonnées utilisées pour transmettre les liens invités. Il s&apos;engage à ne renseigner que les personnes ayant vocation à être conviées à l&apos;événement concerné.
            </p>
          </section>

          <section className="space-y-2">
            <h2 className="text-lg font-bold text-gray-900">3. Utilisation sur le terrain</h2>
            <p>
              Les équipes d&apos;accueil terrain s&apos;engagent à n&apos;utiliser le portail d&apos;émargement qu&apos;aux fins exclusives de vérification et d&apos;orientation des participants durant la tenue de l&apos;événement.
            </p>
          </section>

          <section className="space-y-2">
            <h2 className="text-lg font-bold text-gray-900">4. Disponibilité des services</h2>
            <p>
              HappiGuest met en œuvre tous les moyens raisonnables pour maintenir ses portails accessibles. Les organisateurs doivent vérifier les informations de leur événement et leurs invitations avant le début de l&apos;événement.
            </p>
          </section>
        </div>

        <div className="pt-8 border-t border-gray-200 flex items-center justify-between text-xs">
          <Link href="/confidentialite" className="text-[#5a45fe] hover:underline">
            Consulter la Politique de Confidentialité →
          </Link>
          <Link href="/" className="text-gray-500 hover:text-gray-900">
            Retour à l&apos;accueil
          </Link>
        </div>

      </div>
    </main>
  );
}
