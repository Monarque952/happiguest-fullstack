import type { Metadata } from 'next';
import Link from 'next/link';
import { ExternalLink, CheckCircle2, ArrowRight } from 'lucide-react';
import { portals } from '@/lib/portals';
import { createPageMetadata } from '@/lib/seo';

export const metadata: Metadata = createPageMetadata({
  title: 'Accueil et contrôle des entrées | HappiGuest',
  description: 'Retrouvez les invités et enregistrez les arrivées depuis le portail des équipes d’accueil HappiGuest à Kolwezi.',
  path: '/operations',
});

export default function OperationsPage() {
  return (
    <main className="w-full py-12 md:py-20 bg-white">
      <div className="mx-auto w-full max-w-[1440px] px-4 sm:px-6 lg:px-8 2xl:px-12 space-y-16 md:space-y-24">

        {/* Header */}
        <div className="max-w-4xl space-y-6">
          <div className="flex items-center gap-2 text-xs font-semibold text-emerald-700 uppercase tracking-wider">
            <span>PORTAIL OPÉRATIONS & ACCUEIL TERRAIN</span>
            <span aria-hidden="true" className="text-gray-300">·</span>
            <span className="font-mono text-gray-400">guest.happinesskolwezi.com</span>
          </div>

          <h1 className="text-3xl sm:text-4xl lg:text-5xl font-extrabold text-gray-900 tracking-tight leading-tight">
            L&apos;accueil des invités avec calme, rapidité et certitude.
          </h1>

          <p className="text-base sm:text-lg text-gray-600 leading-relaxed max-w-2xl">
            Sur le terrain, l&apos;équipe doit pouvoir retrouver rapidement la bonne personne. Le portail d&apos;accueil HappiGuest donne aux hôtesses, protocoles et coordinateurs une liste claire à consulter.
          </p>

          <div className="flex flex-wrap items-center gap-4 pt-2">
            <a
              href={portals.operations}
              target="_blank"
              rel="noopener noreferrer"
              className="px-6 py-3 rounded-xl text-xs sm:text-sm font-semibold text-white bg-emerald-600 hover:bg-emerald-700 transition-colors shadow-sm flex items-center gap-2"
            >
              <span>Accéder au Portail Accueil Terrain</span>
              <ExternalLink className="w-4 h-4" />
            </a>
            <Link
              href="/solution"
              className="text-xs sm:text-sm font-semibold text-gray-600 hover:text-gray-900"
            >
              Comprendre l&apos;écosystème →
            </Link>
          </div>
        </div>

        {/* 3 Operational Advantages: Open Editorial Columns (Zero cards) */}
        <div className="space-y-8">
          <div className="border-b border-gray-200 pb-3">
            <h2 className="text-xl sm:text-2xl font-bold text-gray-900">
              Trois atouts majeurs le jour de l&apos;événement
            </h2>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-3 gap-10">
            <div className="space-y-4 pt-4 border-t border-gray-200">
              <div className="text-3xl font-bold text-emerald-600 font-mono">01</div>
              <h3 className="text-lg font-bold text-gray-900">
                Recherche par nom
              </h3>
              <p className="text-sm text-gray-600 leading-relaxed">
                Tapez les premières lettres du nom d&apos;un invité pour afficher sa fiche, son statut de confirmation et les informations disponibles pour l&apos;accueil.
              </p>
            </div>

            <div className="space-y-4 pt-4 border-t border-gray-200">
              <div className="text-3xl font-bold text-emerald-600 font-mono">02</div>
              <h3 className="text-lg font-bold text-gray-900">
                Validation d&apos;entrée en un geste
              </h3>
              <p className="text-sm text-gray-600 leading-relaxed">
                Un geste suffit pour enregistrer l&apos;entrée d&apos;un invité. Le statut est mis à jour dans la liste de l&apos;événement.
              </p>
            </div>

            <div className="space-y-4 pt-4 border-t border-gray-200">
              <div className="text-3xl font-bold text-emerald-600 font-mono">03</div>
              <h3 className="text-lg font-bold text-gray-900">
                Une validation explicite
              </h3>
              <p className="text-sm text-gray-600 leading-relaxed">
                Chaque arrivée est confirmée par l&apos;équipe avant d&apos;être enregistrée, afin de limiter les erreurs de saisie à l&apos;entrée.
              </p>
            </div>
          </div>
        </div>

        {/* Ergonomie terrain list (Open table layout) */}
        <div className="space-y-6 pt-6 border-t border-gray-200">
          <h2 className="text-xl sm:text-2xl font-bold text-gray-900">
            Une ergonomie pensée pour le terrain à Kolwezi
          </h2>

          <div className="divide-y divide-gray-200 text-sm">
            <div className="py-4 grid grid-cols-1 md:grid-cols-12 gap-4 items-baseline">
              <span className="md:col-span-4 font-bold text-gray-900">Aucune application à télécharger</span>
              <p className="md:col-span-8 text-gray-600">Le portail s&apos;ouvre directement dans le navigateur du smartphone via l&apos;adresse <span className="font-mono text-xs text-emerald-700">guest.happinesskolwezi.com</span>.</p>
            </div>

            <div className="py-4 grid grid-cols-1 md:grid-cols-12 gap-4 items-baseline">
              <span className="md:col-span-4 font-bold text-gray-900">Boutons larges et lisibilité forte</span>
              <p className="md:col-span-8 text-gray-600">Une interface centrée sur la recherche et l&apos;enregistrement, adaptée à l&apos;usage sur smartphone ou tablette.</p>
            </div>

            <div className="py-4 grid grid-cols-1 md:grid-cols-12 gap-4 items-baseline">
              <span className="md:col-span-4 font-bold text-gray-900">Coordination continue avec l&apos;organisateur</span>
              <p className="md:col-span-8 text-gray-600">L&apos;équipe travaille à partir de la liste préparée pour l&apos;événement et peut enregistrer les arrivées au fil de l&apos;accueil.</p>
            </div>
          </div>
        </div>

        {/* Direct Action */}
        <div className="pt-8 border-t border-gray-200 flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4">
          <div>
            <div className="text-base font-bold text-gray-900">Prêt pour l&apos;accueil terrain ?</div>
            <div className="text-xs text-gray-500">Ouvrez le portail opérationnel sur votre appareil mobile.</div>
          </div>
          <a
            href={portals.operations}
            target="_blank"
            rel="noopener noreferrer"
            className="px-6 py-3 rounded-xl text-xs sm:text-sm font-semibold text-white bg-emerald-600 hover:bg-emerald-700 transition-colors flex items-center gap-2 shrink-0"
          >
            <span>Ouvrir le Portail Accueil</span>
            <ExternalLink className="w-4 h-4" />
          </a>
        </div>

      </div>
    </main>
  );
}
