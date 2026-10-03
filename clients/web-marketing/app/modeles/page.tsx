import type { Metadata } from 'next';
import Link from 'next/link';
import { ExternalLink, CheckCircle2 } from 'lucide-react';
import { createPageMetadata } from '@/lib/seo';

export const metadata: Metadata = createPageMetadata({
  title: 'Cas d’usage événementiels | HappiGuest',
  description: 'Découvrez comment HappiGuest s’adapte à différents formats d’événements, des réceptions privées aux rencontres professionnelles, officielles et communautaires.',
  path: '/modeles',
});

export default function ModelesPage() {
  const cases = [
    {
      num: '01',
      title: 'Mariages & Réceptions Privées',
      category: 'Célébration Familiale',
      description: 'L\'un des contextes les plus sensibles : préserver l\'intimité de la fête, éviter les convives non prévus et offrir un accueil chaleureux et valorisant à chaque famille.',
      points: [
        'Gestion des accompagnants (+1 et membres de famille)',
        'Informations pratiques disponibles depuis l\'invitation',
        'Accueil organisé à partir de la liste préparée',
        'Moins de dépendance aux listes papier',
      ],
      location: 'Kolwezi · Salles de banquet & réceptions',
    },
    {
      num: '02',
      title: 'Événements d\'Entreprise & Séminaires B2B',
      category: 'Corporate & Affaires',
      description: 'Pour les assemblées générales, journées d\'études, soirées de partenaires miniers ou lancements où la ponctualité et la rigueur sont indispensables.',
      points: [
        'Organisation de l’accueil pour un grand nombre de participants',
        'Identification des départements ou délégations invitées',
        'Lecture des réponses avant le début de la rencontre',
        'Liste d\'accueil consultable par l\'équipe terrain',
      ],
      location: 'Kolwezi · Centres de conférences & hôtels',
    },
    {
      num: '03',
      title: 'Cérémonies Officielles & Galas Institutionnels',
      category: 'Protocole & Prestige',
      description: 'Pour les réceptions protocolaires accueillant des personnalités officielles, diplomatiques ou du secteur minier du Lualaba.',
      points: [
        'Repérage des catégories et informations utiles',
        'Orientation fluide vers les salons et tables réservées',
        'Repères partagés avec les équipes de protocole et d’accueil',
        'Vérification de l\'invitation avant l\'accueil',
      ],
      location: 'Kolwezi · Salons d\'Honneur & résidences',
    },
    {
      num: '04',
      title: 'Rencontres Associatives & Communautaires',
      category: 'Collectifs & Membres',
      description: 'Rassemblements périodiques, célébrations associatives ou assemblées où l\'accueil est opéré par des bénévoles ou des équipes tournantes.',
      points: [
        'Parcours simple à expliquer à l\'équipe d\'accueil',
        'Fonctionne sur les smartphones personnels sans application à installer',
        'Vérification facile des inscrits et des présences',
        'Historique des présences conservé pour la gouvernance',
      ],
      location: 'Kolwezi · Espaces polyvalents',
    },
  ];

  return (
    <main className="w-full py-12 md:py-20 bg-white">
      <div className="mx-auto w-full max-w-[1440px] px-4 sm:px-6 lg:px-8 2xl:px-12 space-y-16 md:space-y-24">

        {/* Header */}
        <div className="max-w-4xl space-y-6">
          <div className="flex items-center gap-2 text-xs font-semibold text-[#5a45fe] uppercase tracking-wider">
            <span>CAS D&apos;USAGE & SCÉNARIOS</span>
            <span aria-hidden="true" className="text-gray-300">·</span>
            <span className="text-gray-500 font-normal">Expérience sur mesure</span>
          </div>

          <h1 className="text-3xl sm:text-4xl lg:text-5xl font-extrabold text-gray-900 tracking-tight leading-tight">
            Une même plateforme, adaptée à différents formats d’événements.
          </h1>

          <p className="text-base sm:text-lg text-gray-600 leading-relaxed max-w-2xl">
            Du mariage intime au grand gala institutionnel, HappiGuest aide à adapter la préparation, l’expérience invité et l’accueil au format de votre événement.
          </p>
        </div>

        {/* 4 Use Cases: Open Editorial Rows (Zero cards) */}
        <div className="divide-y divide-gray-200">
          {cases.map(item => (
            <div key={item.num} className="py-12 first:pt-0 last:pb-0 grid grid-cols-1 xl:grid-cols-12 gap-8 items-start">

              <div className="lg:col-span-4 space-y-2">
                <div className="flex items-center gap-2 text-xs text-gray-500">
                  <span className="font-mono text-xl font-bold text-[#5a45fe]">{item.num}</span>
                  <span aria-hidden="true">·</span>
                  <span className="font-medium text-gray-700">{item.category}</span>
                </div>
                <h2 className="text-2xl font-bold text-gray-900">{item.title}</h2>
                <p className="text-xs text-gray-400 font-mono pt-1">{item.location}</p>
                <p className="text-sm text-gray-600 leading-relaxed pt-2">{item.description}</p>
              </div>

              <div className="lg:col-span-8 space-y-4">
                <div className="space-y-3 pt-2">
                  {item.points.map((pt, idx) => (
                    <div key={idx} className="flex items-start gap-3 text-sm text-gray-700">
                      <CheckCircle2 className="w-4 h-4 text-emerald-600 shrink-0 mt-0.5" />
                      <span>{pt}</span>
                    </div>
                  ))}
                </div>
              </div>

            </div>
          ))}
        </div>

        {/* Bottom CTA */}
        <div className="pt-8 border-t border-gray-200 flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4">
          <div>
            <div className="text-base font-bold text-gray-900">Vous préparez un événement spécifique ?</div>
            <div className="text-xs text-gray-500">Expliquez-nous votre besoin pour une configuration sur mesure.</div>
          </div>
          <Link
            href="/contact"
            className="px-6 py-3 rounded-xl text-xs sm:text-sm font-semibold text-white bg-[#5a45fe] hover:bg-[#4935e8] transition-colors"
          >
            Nous contacter
          </Link>
        </div>

      </div>
    </main>
  );
}
