'use client';

import React, { useState } from 'react';
import Link from 'next/link';
import { ArrowRight, CheckCircle2, MapPin } from 'lucide-react';

export function TemplatesSection() {
  const [selectedId, setSelectedId] = useState<string>('mariage');

  const cases = [
    {
      id: 'mariage',
      category: 'Mariage & Réception Privée',
      title: 'Mariages & Réceptions Familiales',
      subtitle: 'Invitations élégantes, confirmation des convives et accueil personnalisé des familles le jour J.',
      description: 'L\'un des contextes les plus sensibles : préserver l\'intimité de la fête, éviter les convives non prévus et offrir un accueil chaleureux et valorisant à chaque famille.',
      points: [
        'Gestion des accompagnants (+1 et membres de famille)',
        'Accès direct avec indication de la table attribuée',
        'Contrôle d\'accès courtois mais rigoureux à l\'entrée',
        'Zéro feuille de papier froissée à la porte',
      ],
      location: 'Kolwezi · Salle de réception privée',
      gradient: 'from-rose-600 via-pink-600 to-purple-700',
    },
    {
      id: 'corporate',
      category: 'Entreprise & Institutionnel',
      title: 'Séminaires & Conventions B2B',
      subtitle: 'Réunions de cadres, lancements internes et soirées professionnelles avec émargement rapide.',
      description: 'Pour les assemblées, journées d\'études ou soirées de partenaires où la ponctualité et la rigueur sont indispensables.',
      points: [
        'Émargement rapide de centaines de participants sans attente',
        'Identification des départements ou délégations invitées',
        'Jauge exacte des présences pour lancer la plénière',
        'Rapport complet des arrivées disponible dès la clôture',
      ],
      location: 'Centre de conférences · Kolwezi',
      gradient: 'from-[#3b2d88] via-[#5a45fe] to-indigo-600',
    },
    {
      id: 'ceremonie',
      category: 'Protocole & Prestige',
      title: 'Cérémonies Officielles & Galas',
      subtitle: 'Accueil protocolaire, tables réservées, invités d\'honneur et validation rigoureuse des entrées.',
      description: 'Pour les réceptions protocolaires accueillant des personnalités officielles, diplomatiques ou du secteur minier.',
      points: [
        'Reconnaissance immédiate des personnalités de rang VIP',
        'Orientation vers les salons et tables réservées',
        'Coordination fluide avec le protocole et la sécurité',
        'Zéro ambiguïté sur la validité de l\'invitation',
      ],
      location: 'Salon d\'Honneur · Kolwezi',
      gradient: 'from-amber-600 via-amber-700 to-stone-800',
    },
    {
      id: 'communaute',
      category: 'Communauté & Associations',
      title: 'Rencontres Associatives & Communautaires',
      subtitle: 'Rassemblements de membres, assemblées générales et célébrations associatives à Kolwezi.',
      description: 'Rassemblements périodiques, célébrations associatives ou assemblées où l\'accueil est opéré par des bénévoles.',
      points: [
        'Prise en main immédiate par l\'équipe d\'accueil sans formation',
        'Fonctionne sur les smartphones personnels des bénévoles',
        'Vérification facile des membres en règle',
        'Visibilité globale sur la mobilisation du jour',
      ],
      location: 'Espace communautaire · Kolwezi',
      gradient: 'from-emerald-700 via-teal-700 to-cyan-800',
    },
  ];

  const currentCase = cases.find(c => c.id === selectedId) || cases[0];

  return (
    <section className="py-16 md:py-24 bg-white border-b border-gray-100">
      <div className="mx-auto w-full max-w-[1440px] px-4 sm:px-6 lg:px-8 2xl:px-12">

        {/* Header Block */}
        <div className="max-w-3xl space-y-3 mb-12">
          <div className="text-xs font-bold uppercase tracking-widest text-[#5a45fe]">
            CAS D&apos;USAGE
          </div>

          <h2 className="text-2xl sm:text-3xl lg:text-4xl font-extrabold text-[#171725] tracking-tight leading-tight">
            Des configurations éprouvées pour chaque réception.
          </h2>

          <p className="text-sm sm:text-base text-[#55566b] leading-relaxed">
            Qu&apos;il s&apos;agisse d&apos;un mariage intime, d&apos;une convention professionnelle ou d&apos;un grand gala institutionnel, découvrez comment HappiGuest s&apos;adapte aux réalités pratiques du terrain.
          </p>
        </div>

        {/* Interactive Case Showcase without card-in-card clutter */}
        <div className="grid grid-cols-1 xl:grid-cols-12 gap-8 items-start">

          {/* Left: Selector List */}
          <div className="xl:col-span-5 min-w-0 space-y-2">
            <div className="text-xs font-bold uppercase tracking-wider text-gray-400 pb-2">
              Sélectionnez un format :
            </div>
            <div className="space-y-1.5">
              {cases.map((c) => {
                const isActive = c.id === selectedId;
                return (
                  <button
                    key={c.id}
                    onClick={() => setSelectedId(c.id)}
                    className={`w-full text-left p-4 rounded-xl transition-all flex items-start justify-between gap-3 ${
                      isActive
                        ? 'bg-[#f6f5ff] text-gray-900 border-l-4 border-[#5a45fe]'
                        : 'text-gray-600 hover:bg-gray-50'
                    }`}
                  >
                    <div>
                      <div className="text-[11px] font-bold uppercase tracking-wider text-gray-400">
                        {c.category}
                      </div>
                      <div className={`text-sm sm:text-base font-bold ${isActive ? 'text-[#5a45fe]' : 'text-gray-900'}`}>
                        {c.title}
                      </div>
                    </div>
                    {isActive && <span className="text-[#5a45fe] font-bold text-xs mt-1">Actif</span>}
                  </button>
                );
              })}
            </div>

            <div className="pt-4">
              <Link
                href="/modeles"
                className="inline-flex items-center gap-1.5 text-xs font-bold text-[#5a45fe] hover:text-[#4834e0] transition-colors"
              >
                <span>Consulter la page dédiée aux modèles</span>
                <ArrowRight className="w-3.5 h-3.5" />
              </Link>
            </div>
          </div>

          {/* Right: Detailed View Pane */}
          <div className="xl:col-span-7 min-w-0 bg-[#fafbff] border border-gray-100 rounded-3xl p-6 sm:p-10 space-y-6">
            <div className={`h-32 sm:h-40 rounded-2xl bg-gradient-to-r ${currentCase.gradient} p-6 text-white flex flex-col justify-between`}>
              <span className="text-[11px] font-bold uppercase tracking-wider bg-black/25 px-2.5 py-0.5 rounded-full w-max">
                {currentCase.category}
              </span>
              <div>
                <h3 className="text-xl sm:text-2xl font-bold">{currentCase.title}</h3>
                <div className="text-xs text-white/80 mt-1 flex items-center gap-1">
                  <MapPin className="w-3 h-3" />
                  <span>{currentCase.location}</span>
                </div>
              </div>
            </div>

            <div className="space-y-4">
              <p className="text-sm text-gray-700 leading-relaxed">
                {currentCase.description}
              </p>

              <div className="pt-2 border-t border-gray-200/60">
                <div className="text-xs font-bold text-gray-900 uppercase tracking-wider mb-3">
                  Points clés pour ce format :
                </div>
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5 text-xs text-gray-700">
                  {currentCase.points.map((pt, i) => (
                    <div key={i} className="flex items-start gap-2">
                      <CheckCircle2 className="w-3.5 h-3.5 text-emerald-600 shrink-0 mt-0.5" />
                      <span>{pt}</span>
                    </div>
                  ))}
                </div>
              </div>
            </div>

            <div className="pt-2 flex items-center justify-between">
              <Link
                href="/contact"
                className="px-6 py-2.5 rounded-full text-xs font-bold text-white bg-[#5a45fe] hover:bg-[#4834e0] transition-colors shadow-xs"
              >
                Préparer un événement similaire
              </Link>
              <Link
                href="/modeles"
                className="text-xs font-medium text-gray-500 hover:text-gray-900"
              >
                Détails du cas d&apos;usage →
              </Link>
            </div>
          </div>

        </div>

      </div>
    </section>
  );
}
