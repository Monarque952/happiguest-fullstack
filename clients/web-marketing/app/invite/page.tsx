import type { Metadata } from 'next';
import Link from 'next/link';
import { ExternalLink, CheckCircle2 } from 'lucide-react';
import { portals } from '@/lib/portals';
import { createPageMetadata } from '@/lib/seo';

export const metadata: Metadata = createPageMetadata({
  title: 'Invitation et RSVP en ligne | HappiGuest',
  description: 'Découvrez l’espace invité HappiGuest : lien personnalisé, informations publiées par l’organisateur et réponse RSVP en ligne.',
  path: '/invite',
});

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
            Une invitation claire, une réponse guidée.
          </h1>

          <p className="text-base sm:text-lg text-gray-600 leading-relaxed max-w-2xl">
            Pour vos convives, l&apos;expérience HappiGuest reste simple et accessible. Aucun mot de passe ni création de compte ne sont nécessaires : un lien personnalisé suffit pour consulter les informations publiées et répondre au RSVP.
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
                Confirmation RSVP simple
              </h3>
              <p className="text-sm text-gray-600 leading-relaxed">
                Il indique &ldquo;Je serai présent&rdquo; ou &ldquo;Je ne pourrai pas venir&rdquo; depuis son invitation, sans formulaire complexe.
              </p>
            </div>

            <div className="space-y-4 pt-4 border-t border-gray-200">
              <div className="text-3xl font-bold text-indigo-600 font-mono">03</div>
              <h3 className="text-lg font-bold text-gray-900">
                Informations pratiques & accueil
              </h3>
              <p className="text-sm text-gray-600 leading-relaxed">
                L&apos;invité consulte les informations publiées pour l&apos;événement et confirme les personnes présentes depuis son téléphone.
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
              <span className="md:col-span-4 font-bold text-gray-900">Accès depuis le lien reçu</span>
              <p className="md:col-span-8 text-gray-600">L&apos;invité ouvre le lien transmis par l&apos;organisateur depuis le navigateur de son téléphone.</p>
            </div>

            <div className="py-4 grid grid-cols-1 md:grid-cols-12 gap-4 items-baseline">
              <span className="md:col-span-4 font-bold text-gray-900">Informations pratiques</span>
              <p className="md:col-span-8 text-gray-600">Les informations sont rechargées depuis le service lorsque l&apos;invité ouvre ou actualise son lien en ligne.</p>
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
            <div className="text-base font-bold text-gray-900">Découvrir le portail invité</div>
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
