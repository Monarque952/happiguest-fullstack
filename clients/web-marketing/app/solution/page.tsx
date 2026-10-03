import type { Metadata } from 'next';
import Link from 'next/link';
import { ArrowRight, CheckCircle2, ExternalLink } from 'lucide-react';
import { portals } from '@/lib/portals';

export const metadata: Metadata = {
  title: 'La Solution HappiGuest | Un écosystème unifié pour vos événements',
  description: 'Découvrez comment HappiGuest relie l\'organisateur, l\'équipe d\'accueil sur le terrain et l\'invité pour une continuité totale.',
};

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
            Une chaîne continue de l&apos;invitation au passage de porte.
          </h1>

          <p className="text-base sm:text-lg text-gray-600 leading-relaxed">
            Les dysfonctionnements d&apos;accueil lors d&apos;un événement ne viennent pas d&apos;un manque de bonne volonté, mais de la déconnexion entre les listes de l&apos;organisateur et la réalité du terrain. HappiGuest synchronise ces mondes en un flux unique et instantané.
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
              Les trois espaces au cœur de la solution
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
                  L&apos;interface de préparation et de pilotage où vous configurez l&apos;événement, importez vos listes et suivez les RSVP en continu.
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
                    <strong className="block text-gray-900 font-semibold">Génération des invitations</strong>
                    <span className="text-gray-600">Liens nominatifs directs sans mot de passe à transmettre.</span>
                  </div>
                  <div className="p-4 rounded-xl bg-slate-50 border border-gray-100 space-y-1">
                    <strong className="block text-gray-900 font-semibold">Jauge de présence en direct</strong>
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
                  Le portail terrain dédié à vos équipes d&apos;accueil, hôtesses et agents pour valider les entrées en quelques secondes.
                </p>
              </div>
              <div className="lg:col-span-8 space-y-4">
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 text-xs sm:text-sm text-gray-700">
                  <div className="p-4 rounded-xl bg-white border border-gray-200/80 space-y-1">
                    <strong className="block text-gray-900 font-semibold">Recherche ultra-rapide</strong>
                    <span className="text-gray-600">Tapez les premières lettres du nom pour retrouver immédiatement l&apos;invité.</span>
                  </div>
                  <div className="p-4 rounded-xl bg-white border border-gray-200/80 space-y-1">
                    <strong className="block text-gray-900 font-semibold">Pointage en un geste</strong>
                    <span className="text-gray-600">Bouton de validation d&apos;entrée large et sans risque d&apos;erreur.</span>
                  </div>
                  <div className="p-4 rounded-xl bg-white border border-gray-200/80 space-y-1">
                    <strong className="block text-gray-900 font-semibold">Synchronisation multi-portes</strong>
                    <span className="text-gray-600">Aucun invité ne peut être émargé deux fois même sur plusieurs accès.</span>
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
                    <strong className="block text-gray-900 font-semibold">Confirmation RSVP en un clic</strong>
                    <span className="text-gray-600">L&apos;invité confirme ou décline instantanément sans formulaire lourd.</span>
                  </div>
                  <div className="p-4 rounded-xl bg-slate-50 border border-gray-100 space-y-1">
                    <strong className="block text-gray-900 font-semibold">Détails d&apos;accès & localisation</strong>
                    <span className="text-gray-600">Adresse de la salle, horaires et informations vestimentaires.</span>
                  </div>
                  <div className="p-4 rounded-xl bg-slate-50 border border-gray-100 space-y-1">
                    <strong className="block text-gray-900 font-semibold">Attribution de table & rang</strong>
                    <span className="text-gray-600">Permet à l&apos;invité de connaître son placement dès son arrivée.</span>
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
            <span>SYNCHRONISATION PERMANENTE</span>
          </div>

          <h3 className="text-2xl sm:text-3xl font-extrabold text-white">
            Une mise à jour en direct sans jamais perdre le fil
          </h3>

          <p className="text-sm sm:text-base text-slate-300 max-w-3xl leading-relaxed">
            Dès qu&apos;un invité clique sur son invitation pour confirmer sa venue, son statut passe en vert sur le tableau de bord de l&apos;organisateur et sur le terminal de l&apos;équipe d&apos;accueil. Lorsqu&apos;il franchit la porte, son entrée est émargée en direct, évitant tout doublon ou malentendu.
          </p>

          <div className="pt-4 flex flex-wrap items-center gap-6 text-xs text-slate-300 border-t border-slate-800">
            <span className="flex items-center gap-2">
              <CheckCircle2 className="w-4 h-4 text-emerald-400" />
              0 décalage entre les portes
            </span>
            <span className="flex items-center gap-2">
              <CheckCircle2 className="w-4 h-4 text-emerald-400" />
              Données hébergées en haute sécurité
            </span>
            <span className="flex items-center gap-2">
              <CheckCircle2 className="w-4 h-4 text-emerald-400" />
              Adapté aux réceptions de 50 à 2 000+ invités
            </span>
          </div>
        </div>

      </div>
    </main>
  );
}
