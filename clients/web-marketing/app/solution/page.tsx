import type { Metadata } from 'next';
import Link from 'next/link';
import { ArrowRight, CheckCircle2, ExternalLink } from 'lucide-react';
import { portals } from '@/lib/portals';
import { createPageMetadata } from '@/lib/seo';

export const metadata: Metadata = createPageMetadata({
  title: 'Solution événementielle connectée | HappiGuest',
  description: 'Découvrez comment HappiGuest relie chaque étape d’un événement et les rôles de l’organisateur, de l’invité et de l’équipe d’accueil autour des mêmes informations.',
  path: '/solution',
});

export default function SolutionPage() {
  return (
    <main className="w-full py-12 md:py-20 bg-white">
      <div className="mx-auto w-full max-w-[1440px] px-4 sm:px-6 lg:px-8 2xl:px-12 space-y-16 md:space-y-24">

        {/* Hero Section of Solution Page */}
        <div className="max-w-4xl space-y-6">
          <div className="flex items-center gap-2 text-xs font-semibold text-[#5a45fe] uppercase tracking-wider">
            <span>Écosystème Connecté HappiGuest</span>
            <span aria-hidden="true" className="text-gray-300">·</span>
            <span className="text-gray-500 font-normal">Architecture 360°</span>
          </div>

          <h1 className="text-3xl sm:text-4xl lg:text-5xl font-extrabold text-gray-900 tracking-tight leading-tight">
            Un même écosystème pour chaque étape de votre événement.
          </h1>

          <p className="text-base sm:text-lg text-gray-600 leading-relaxed">
            Les difficultés d&apos;accueil viennent souvent d&apos;informations dispersées entre la préparation, les invités et le terrain. HappiGuest rassemble ces usages autour d&apos;un même événement, avec un espace adapté à chaque rôle.
          </p>

          <div className="flex flex-wrap items-center gap-3 pt-2">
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
              href="/contact"
              className="px-6 py-3 rounded-xl text-xs sm:text-sm font-semibold text-gray-800 bg-gray-100 hover:bg-gray-200 transition-colors"
            >
              Planifier une démonstration
            </Link>
          </div>
        </div>

        {/* 3 Pillars Editorial Rows */}
        <div className="space-y-8">
          <div className="border-b border-gray-200 pb-4">
            <h2 className="text-2xl sm:text-3xl font-extrabold text-gray-900">
              Les espaces disponibles aujourd’hui
            </h2>
            <p className="text-xs sm:text-sm text-gray-500 mt-1">
              Chaque espace a un rôle précis, conçu pour l&apos;utilisateur final sans complexité superflue.
            </p>
          </div>

          <div className="divide-y divide-gray-200/80 bg-white rounded-2xl border border-gray-200/80 overflow-hidden">

            {/* Row 1: Espace Organisateur */}
            <div className="p-6 sm:p-10 grid grid-cols-1 xl:grid-cols-12 gap-8 items-center">
              <div className="lg:col-span-4 space-y-2">
                <span className="text-xs font-mono text-[#5a45fe] font-bold">ESPACE 01</span>
                <h3 className="text-2xl font-bold text-gray-900">Espace Organisateur</h3>
                <p className="text-xs text-gray-500 font-mono">
                  organisateur.happinesskolwezi.com
                </p>
                <p className="text-xs sm:text-sm text-gray-600 pt-2">
                  L&apos;interface de préparation et de pilotage où vous organisez les invitations, les tables et le suivi RSVP de l&apos;événement.
                </p>
              </div>
              <div className="lg:col-span-8 space-y-4">
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 text-xs sm:text-sm text-gray-700">
                  <div className="p-4 rounded-xl bg-slate-50 border border-gray-100 space-y-1">
                    <strong className="block text-gray-900 font-semibold">Centralisation des paramètres</strong>
                    <span className="text-gray-600">Date, horaires, lieu de réception à Kolwezi et consignes.</span>
                  </div>
                  <div className="p-4 rounded-xl bg-slate-50 border border-gray-100 space-y-1">
                    <strong className="block text-gray-900 font-semibold">Segmentation des listes</strong>
                    <span className="text-gray-600">Catégories VIP, Partenaires, Famille et attribution des tables.</span>
                  </div>
                  <div className="p-4 rounded-xl bg-slate-50 border border-gray-100 space-y-1">
                    <strong className="block text-gray-900 font-semibold">Liens invités nominatifs</strong>
                    <span className="text-gray-600">Un lien à transmettre pour chaque invitation créée.</span>
                  </div>
                  <div className="p-4 rounded-xl bg-slate-50 border border-gray-100 space-y-1">
                    <strong className="block text-gray-900 font-semibold">Lecture des réponses reçues</strong>
                    <span className="text-gray-600">Suivi des émargements à l&apos;entrée sans interrompre les équipes.</span>
                  </div>
                </div>
                <div className="flex items-center gap-4 pt-2">
                  <Link href="/organisateur" className="text-xs font-semibold text-[#5a45fe] hover:underline flex items-center gap-1 group">
                    <span>Explorer l&apos;Espace Organisateur</span>
                    <ArrowRight className="w-3.5 h-3.5 group-hover:translate-x-0.5 transition-transform" />
                  </Link>
                </div>
              </div>
            </div>

            {/* Row 2: Espace Opérations & Accueil */}
            <div className="p-6 sm:p-10 grid grid-cols-1 xl:grid-cols-12 gap-8 items-center bg-slate-50/40">
              <div className="lg:col-span-4 space-y-2">
                <span className="text-xs font-mono text-emerald-600 font-bold">ESPACE 02</span>
                <h3 className="text-2xl font-bold text-gray-900">Accueil & Opérations</h3>
                <p className="text-xs text-gray-500 font-mono">
                  guest.happinesskolwezi.com
                </p>
                <p className="text-xs sm:text-sm text-gray-600 pt-2">
                  Le portail terrain dédié à vos équipes d&apos;accueil, hôtesses et agents pour rechercher un invité et enregistrer son arrivée.
                </p>
              </div>
              <div className="lg:col-span-8 space-y-4">
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 text-xs sm:text-sm text-gray-700">
                  <div className="p-4 rounded-xl bg-white border border-gray-200/80 space-y-1">
                    <strong className="block text-gray-900 font-semibold">Recherche ultra-rapide</strong>
                    <span className="text-gray-600">Recherchez un invité par son nom ou sa référence.</span>
                  </div>
                  <div className="p-4 rounded-xl bg-white border border-gray-200/80 space-y-1">
                    <strong className="block text-gray-900 font-semibold">Pointage en un geste</strong>
                    <span className="text-gray-600">Bouton de validation d&apos;entrée large et sans risque d&apos;erreur.</span>
                  </div>
                  <div className="p-4 rounded-xl bg-white border border-gray-200/80 space-y-1">
                    <strong className="block text-gray-900 font-semibold">Validation de l&apos;arrivée</strong>
                    <span className="text-gray-600">La capacité autorisée est contrôlée avant chaque enregistrement d&apos;arrivée.</span>
                  </div>
                  <div className="p-4 rounded-xl bg-white border border-gray-200/80 space-y-1">
                    <strong className="block text-gray-900 font-semibold">Zéro installation préalable</strong>
                    <span className="text-gray-600">S&apos;ouvre directement dans le navigateur du smartphone ou de la tablette.</span>
                  </div>
                </div>
                <div className="flex items-center gap-4 pt-2">
                  <Link href="/operations" className="text-xs font-semibold text-emerald-700 hover:underline flex items-center gap-1 group">
                    <span>Explorer le Portail Opérations</span>
                    <ArrowRight className="w-3.5 h-3.5 group-hover:translate-x-0.5 transition-transform" />
                  </Link>
                </div>
              </div>
            </div>

            {/* Row 3: Expérience Invité */}
            <div className="p-6 sm:p-10 grid grid-cols-1 xl:grid-cols-12 gap-8 items-center">
              <div className="lg:col-span-4 space-y-2">
                <span className="text-xs font-mono text-indigo-600 font-bold">ESPACE 03</span>
                <h3 className="text-2xl font-bold text-gray-900">Expérience Invité</h3>
                <p className="text-xs text-gray-500 font-mono">
                  invite.happinesskolwezi.com
                </p>
                <p className="text-xs sm:text-sm text-gray-600 pt-2">
                  L&apos;interface accessible à vos convives pour consulter l&apos;invitation, confirmer leur RSVP et retrouver toutes les consignes pratiques.
                </p>
              </div>
              <div className="lg:col-span-8 space-y-4">
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 text-xs sm:text-sm text-gray-700">
                  <div className="p-4 rounded-xl bg-slate-50 border border-gray-100 space-y-1">
                    <strong className="block text-gray-900 font-semibold">Invitation numérique élégante</strong>
                    <span className="text-gray-600">Mise en page soignée, sobre et personnalisée au nom du convive.</span>
                  </div>
                  <div className="p-4 rounded-xl bg-slate-50 border border-gray-100 space-y-1">
                    <strong className="block text-gray-900 font-semibold">Confirmation RSVP guidée</strong>
                    <span className="text-gray-600">L&apos;invité indique sa réponse et confirme les personnes présentes lorsque nécessaire.</span>
                  </div>
                  <div className="p-4 rounded-xl bg-slate-50 border border-gray-100 space-y-1">
                    <strong className="block text-gray-900 font-semibold">Informations publiées</strong>
                    <span className="text-gray-600">Le lieu et les informations configurées par l&apos;organisateur sont visibles depuis le lien invité.</span>
                  </div>
                  <div className="p-4 rounded-xl bg-slate-50 border border-gray-100 space-y-1">
                    <strong className="block text-gray-900 font-semibold">Réponse pour une invitation individuelle ou de groupe</strong>
                    <span className="text-gray-600">Le parcours permet de confirmer les personnes concernées par l&apos;invitation.</span>
                  </div>
                </div>
                <div className="flex items-center gap-4 pt-2">
                  <Link href="/invite" className="text-xs font-semibold text-indigo-600 hover:underline flex items-center gap-1 group">
                    <span>Explorer le Portail Invité</span>
                    <ArrowRight className="w-3.5 h-3.5 group-hover:translate-x-0.5 transition-transform" />
                  </Link>
                </div>
              </div>
            </div>

          </div>
        </div>

        {/* Real-time sync explanation */}
        <div className="p-8 sm:p-12 rounded-2xl bg-slate-900 text-white space-y-6">
          <div className="flex items-center gap-2 text-xs font-mono text-emerald-400">
            <span className="w-2 h-2 rounded-full bg-emerald-400 inline-block animate-pulse" />
            <span>UN MÊME FIL D&apos;INFORMATION</span>
          </div>

          <h3 className="text-2xl sm:text-3xl font-extrabold text-white">
            Une organisation lisible pour chaque étape
          </h3>

          <p className="text-sm sm:text-base text-slate-300 max-w-3xl leading-relaxed">
            L&apos;organisateur prépare l&apos;événement et suit les réponses. L&apos;invité consulte son lien personnel et indique sa présence. Le jour J, l&apos;équipe d&apos;accueil retrouve la personne dans la liste et enregistre son arrivée.
          </p>

          <div className="pt-4 flex flex-wrap items-center gap-6 text-xs text-slate-300 border-t border-slate-800">
            <span className="flex items-center gap-2">
              <CheckCircle2 className="w-4 h-4 text-emerald-400" />
              Une information partagée entre les espaces
            </span>
            <span className="flex items-center gap-2">
              <CheckCircle2 className="w-4 h-4 text-emerald-400" />
              Données hébergées en haute sécurité
            </span>
            <span className="flex items-center gap-2">
              <CheckCircle2 className="w-4 h-4 text-emerald-400" />
              Des parcours adaptés aux différents formats d’événements
            </span>
          </div>
        </div>

      </div>
    </main>
  );
}
