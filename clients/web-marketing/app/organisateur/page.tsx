import type { Metadata } from 'next';
import Link from 'next/link';
import { ExternalLink, CheckCircle2, ArrowRight } from 'lucide-react';
import { portals } from '@/lib/portals';

export const metadata: Metadata = {
  title: 'Espace Organisateur HappiGuest | Préparez et pilotez vos événements',
  description: 'Gérez vos fiches d\'événements, vos listes d\'invités et distribuez les invitations. Accès direct au portail organisateur HappiGuest.',
};

export default function OrganisateurPage() {
  return (
    <main className="w-full py-12 md:py-20 bg-white">
      <div className="mx-auto w-full max-w-[1440px] px-4 sm:px-6 lg:px-8 2xl:px-12 space-y-16 md:space-y-24">

        {/* Header */}
        <div className="max-w-4xl space-y-6">
          <div className="flex items-center gap-2 text-xs font-semibold text-[#5a45fe] uppercase tracking-wider">
            <span>ESPACE ORGANISATEUR</span>
            <span aria-hidden="true" className="text-gray-300">·</span>
            <span className="font-mono text-gray-400">guest.happinesskolwezi.com/organizer</span>
          </div>

          <h1 className="text-3xl sm:text-4xl lg:text-5xl font-extrabold text-gray-900 tracking-tight leading-tight">
            Tout commence par une préparation claire et sans stress.
          </h1>

          <p className="text-base sm:text-lg text-gray-600 leading-relaxed max-w-2xl">
            L&apos;Espace Organisateur HappiGuest est votre tableau de bord de référence pour configurer vos événements, ordonner vos listes de convives et suivre l&apos;évolution des confirmations en temps réel.
          </p>

          <div className="flex flex-wrap items-center gap-4 pt-2">
            <a
              href={portals.organizer}
              target="_blank"
              rel="noopener noreferrer"
              className="px-6 py-3 rounded-xl text-xs sm:text-sm font-semibold text-white bg-[#5a45fe] hover:bg-[#4935e8] transition-colors shadow-sm flex items-center gap-2"
            >
              <span>Accéder à l&apos;Espace Organisateur</span>
              <ExternalLink className="w-4 h-4" />
            </a>
            <Link
              href="/solution"
              className="text-xs sm:text-sm font-semibold text-gray-600 hover:text-gray-900"
            >
              Comprendre les 3 espaces →
            </Link>
          </div>
        </div>

        {/* 3 Steps: Open Editorial Timeline (Zero cards) */}
        <div className="space-y-8">
          <div className="border-b border-gray-200 pb-3">
            <h2 className="text-xl sm:text-2xl font-bold text-gray-900">
              Le parcours en trois étapes simples
            </h2>
          </div>

          <div className="grid grid-cols-1 md:grid-cols-3 gap-10">
            <div className="space-y-4 pt-4 border-t border-gray-200">
              <div className="text-3xl font-bold text-[#5a45fe] font-mono">01</div>
              <h3 className="text-lg font-bold text-gray-900">
                Paramétrez votre événement
              </h3>
              <p className="text-sm text-gray-600 leading-relaxed">
                Indiquez le nom officiel, le lieu précis à Kolwezi, la date, l&apos;horaire de début et les instructions particulières (dress code, accès parking, protocole).
              </p>
            </div>

            <div className="space-y-4 pt-4 border-t border-gray-200">
              <div className="text-3xl font-bold text-[#5a45fe] font-mono">02</div>
              <h3 className="text-lg font-bold text-gray-900">
                Importez et classez vos invités
              </h3>
              <p className="text-sm text-gray-600 leading-relaxed">
                Structurez votre liste par catégories (VIP, Famille, Partenaires d&apos;affaires, Corps diplomatique) et attribuez si nécessaire une table ou un rang nominatif.
              </p>
            </div>

            <div className="space-y-4 pt-4 border-t border-gray-200">
              <div className="text-3xl font-bold text-[#5a45fe] font-mono">03</div>
              <h3 className="text-lg font-bold text-gray-900">
                Suivez les confirmations & pilotez
              </h3>
              <p className="text-sm text-gray-600 leading-relaxed">
                Transmettez les liens individuels. À chaque réponse, votre tableau de bord s&apos;ajuste immédiatement. Le jour J, observez les arrivées en direct.
              </p>
            </div>
          </div>
        </div>

        {/* Organizer Capabilities List (Open table layout) */}
        <div className="space-y-6 pt-6 border-t border-gray-200">
          <h2 className="text-xl sm:text-2xl font-bold text-gray-900">
            Ce que vous pouvez réaliser dans votre espace
          </h2>

          <div className="divide-y divide-gray-200 text-sm">
            <div className="py-4 grid grid-cols-1 md:grid-cols-12 gap-4 items-baseline">
              <span className="md:col-span-4 font-bold text-gray-900">Gestion unifiée des fiches d&apos;événements</span>
              <p className="md:col-span-8 text-gray-600">Centralisez toutes les informations clés au même endroit modifiables à tout moment.</p>
            </div>

            <div className="py-4 grid grid-cols-1 md:grid-cols-12 gap-4 items-baseline">
              <span className="md:col-span-4 font-bold text-gray-900">Génération des invitations nominatives</span>
              <p className="md:col-span-8 text-gray-600">Créez des accès individuels pour chaque invité sans obliger vos convives à retenir un mot de passe.</p>
            </div>

            <div className="py-4 grid grid-cols-1 md:grid-cols-12 gap-4 items-baseline">
              <span className="md:col-span-4 font-bold text-gray-900">Segmentation & attribution de places</span>
              <p className="md:col-span-8 text-gray-600">Assignez des tables, salons ou rangs d&apos;honneur pour orienter vos invités dès leur arrivée.</p>
            </div>

            <div className="py-4 grid grid-cols-1 md:grid-cols-12 gap-4 items-baseline">
              <span className="md:col-span-4 font-bold text-gray-900">Suivi de jauge & statistiques</span>
              <p className="md:col-span-8 text-gray-600">Visualisez en direct le taux de confirmation RSVP et le nombre exact de personnes présentes dans la salle.</p>
            </div>
          </div>
        </div>

        {/* Direct Action Link */}
        <div className="pt-8 border-t border-gray-200 flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4">
          <div>
            <div className="text-base font-bold text-gray-900">Prêt à créer votre prochain événement ?</div>
            <div className="text-xs text-gray-500">Accédez directement à votre console d&apos;organisation en ligne.</div>
          </div>
          <a
            href={portals.organizer}
            target="_blank"
            rel="noopener noreferrer"
            className="px-6 py-3 rounded-xl text-xs sm:text-sm font-semibold text-white bg-[#5a45fe] hover:bg-[#4935e8] transition-colors flex items-center gap-2 shrink-0"
          >
            <span>Ouvrir l&apos;Espace Organisateur</span>
            <ExternalLink className="w-4 h-4" />
          </a>
        </div>

      </div>
    </main>
  );
}
