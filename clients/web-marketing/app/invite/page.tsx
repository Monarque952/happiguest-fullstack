import type { Metadata } from 'next';
import Link from 'next/link';
import { ExternalLink, CheckCircle2 } from 'lucide-react';
import { portals } from '@/lib/portals';

export const metadata: Metadata = {
  title: 'Expérience Invité | HappiGuest',
  description: 'Découvrez comment vos invités reçoivent leur invitation, confirment leur présence et consultent les informations pratiques.',
};

export default function InvitePage() {
  return (
    <main className="w-full py-12 md:py-20 bg-white">
      <div className="mx-auto w-full max-w-[1440px] px-4 sm:px-6 lg:px-8 2xl:px-12 space-y-16 md:space-y-24">

        {/* Header */}
        <div className="max-w-4xl space-y-6">
          <div className="flex items-center gap-2 text-xs font-semibold text-indigo-600 uppercase tracking-wider">
            <span>EXPÉRIENCE CONVIVE & RSVP</span>
            <span aria-hidden="true" className="text-gray-300">·</span>
            <span className="font-mono text-gray-400">invite.happinesskolwezi.com</span>
          </div>

          <h1 className="text-3xl sm:text-4xl lg:text-5xl font-extrabold text-gray-900 tracking-tight leading-tight">
            Une invitation valorisante, une réponse en un clic.
          </h1>

          <p className="text-base sm:text-lg text-gray-600 leading-relaxed max-w-2xl">
            Pour vos convives, l&apos;expérience HappiGuest est synonyme d&apos;élégance et de simplicité. Aucun mot de passe à mémoriser, aucune création de compte : un lien personnalisé suffit pour accéder à tous les détails de la réception.
          </p>

          <div className="flex flex-wrap items-center gap-4 pt-2">
            <a
              href={portals.guest}
              target="_blank"
              rel="noopener noreferrer"
              className="px-6 py-3 rounded-xl text-xs sm:text-sm font-semibold text-white bg-indigo-600 hover:bg-indigo-700 transition-colors shadow-sm flex items-center gap-2"
            >
              <span>Tester le Portail Invités</span>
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

        {/* 3 Guest Journey Steps: Open Editorial Timeline (Zero cards) */}
        <div className="space-y-8">
          <div className="border-b border-gray-200 pb-3">
            <h2 className="text-xl sm:text-2xl font-bold text-gray-900">
              Le parcours invité en trois temps
            </h2>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-3 gap-10">
            <div className="space-y-4 pt-4 border-t border-gray-200">
              <div className="text-3xl font-bold text-indigo-600 font-mono">01</div>
              <h3 className="text-lg font-bold text-gray-900">
                Réception de l&apos;invitation
              </h3>
              <p className="text-sm text-gray-600 leading-relaxed">
                L&apos;invité reçoit son lien personnel par message, e-mail ou WhatsApp. En cliquant, il découvre la carte d&apos;invitation soignée et personnalisée à son nom.
              </p>
            </div>

            <div className="space-y-4 pt-4 border-t border-gray-200">
              <div className="text-3xl font-bold text-indigo-600 font-mono">02</div>
              <h3 className="text-lg font-bold text-gray-900">
                Confirmation RSVP instantanée
              </h3>
              <p className="text-sm text-gray-600 leading-relaxed">
                En un clic, il indique &ldquo;Je serai présent&rdquo; ou &ldquo;Je ne pourrai pas venir&rdquo;. La confirmation s&apos;enregistre immédiatement sans formulaire complexe.
              </p>
            </div>

            <div className="space-y-4 pt-4 border-t border-gray-200">
              <div className="text-3xl font-bold text-indigo-600 font-mono">03</div>
              <h3 className="text-lg font-bold text-gray-900">
                Informations pratiques & accueil
              </h3>
              <p className="text-sm text-gray-600 leading-relaxed">
                L&apos;invité retrouve l&apos;adresse de la salle, les horaires d&apos;accueil, le dress code et son éventuelle table attribuée pour un accueil sans hésitation le jour J.
              </p>
            </div>
          </div>
        </div>

        {/* Guest Benefits List (Open table layout) */}
        <div className="space-y-6 pt-6 border-t border-gray-200">
          <h2 className="text-xl sm:text-2xl font-bold text-gray-900">
            Ce que vos invités apprécient
          </h2>

          <div className="divide-y divide-gray-200 text-sm">
            <div className="py-4 grid grid-cols-1 md:grid-cols-12 gap-4 items-baseline">
              <span className="md:col-span-4 font-bold text-gray-900">Accès immédiat sans compte</span>
              <p className="md:col-span-8 text-gray-600">Aucun mot de passe ni téléchargement d&apos;application requis. Tout fonctionne directement dans le navigateur mobile.</p>
            </div>

            <div className="py-4 grid grid-cols-1 md:grid-cols-12 gap-4 items-baseline">
              <span className="md:col-span-4 font-bold text-gray-900">Mise à jour en temps réel</span>
              <p className="md:col-span-8 text-gray-600">Si un changement d&apos;horaire ou une consigne est ajustée par l&apos;organisateur, l&apos;invité dispose toujours de la version à jour.</p>
            </div>

            <div className="py-4 grid grid-cols-1 md:grid-cols-12 gap-4 items-baseline">
              <span className="md:col-span-4 font-bold text-gray-900">Respect de la confidentialité</span>
              <p className="md:col-span-8 text-gray-600">Les données personnelles et de présence sont protégées et uniquement accessibles aux organisateurs autorisés.</p>
            </div>
          </div>
        </div>

        {/* Direct Action */}
        <div className="pt-8 border-t border-gray-200 flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4">
          <div>
            <div className="text-base font-bold text-gray-900">Découvrir le portail invité en direct</div>
            <div className="text-xs text-gray-500">Testez l&apos;interface participant sur mobile.</div>
          </div>
          <a
            href={portals.guest}
            target="_blank"
            rel="noopener noreferrer"
            className="px-6 py-3 rounded-xl text-xs sm:text-sm font-semibold text-white bg-indigo-600 hover:bg-indigo-700 transition-colors flex items-center gap-2 shrink-0"
          >
            <span>Ouvrir le Portail Invité</span>
            <ExternalLink className="w-4 h-4" />
          </a>
        </div>

      </div>
    </main>
  );
}
