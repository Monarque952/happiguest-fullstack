import type { Metadata } from 'next';
import Link from 'next/link';
import { ExternalLink, CheckCircle2 } from 'lucide-react';
import { portals } from '@/lib/portals';

export const metadata: Metadata = {
  title: 'Catalogue des Fonctionnalités | HappiGuest',
  description: 'Découvrez l\'ensemble des fonctionnalités de l\'écosystème HappiGuest : Préparer, Inviter, Accueillir et Suivre vos événements.',
};

export default function FonctionnalitesPage() {
  const sections = [
    {
      id: 'preparer',
      num: '01',
      role: 'Espace Organisateur',
      title: 'Préparer l\'événement',
      desc: 'Toutes les capacités nécessaires pour configurer la réception et ordonner les convives avant le jour J.',
      portalLink: portals.organizer,
      portalLabel: 'Ouvrir l\'Espace Organisateur',
      items: [
        {
          title: 'Fiche d\'événement centralisée',
          desc: 'Date, horaires d\'accueil, adresse de la salle à Kolwezi, instructions vestimentaires et consignes d\'accès.',
        },
        {
          title: 'Gestion des listes de convives',
          desc: 'Saisie, importation et structuration de la liste d\'invités par catégories (VIP, Protocole, Partenaires).',
        },
        {
          title: 'Préparation des accès nominatifs',
          desc: 'Génération automatique des liens individuels associés à chaque invité pour une transmission sans mot de passe.',
        },
      ],
    },
    {
      id: 'inviter',
      num: '02',
      role: 'Expérience Invité',
      title: 'Inviter & Récolter les RSVP',
      desc: 'Offrez une expérience fluide à vos invités sans friction ni création de compte obligatoire.',
      portalLink: portals.guest,
      portalLabel: 'Tester le Portail Invité',
      items: [
        {
          title: 'Invitation mobile responsive',
          desc: 'Présentation soignée, claire et accessible sur n\'importe quel téléphone sans nécessiter d\'application dédiée.',
        },
        {
          title: 'Confirmation de présence directe',
          desc: 'L\'invité indique s\'il sera présent ou empêché en un seul clic. La réponse s\'enregistre immédiatement.',
        },
        {
          title: 'Détails pratiques à portée de main',
          desc: 'Localisation de la salle à Kolwezi, horaires d\'ouverture des portes et programme consultables à tout moment.',
        },
      ],
    },
    {
      id: 'accueillir',
      num: '03',
      role: 'Opérations Terrain',
      title: 'Accueillir & Émarger',
      desc: 'Donnez à l\'équipe d\'accueil à la porte les moyens d\'être rapide, cordiale et sûre.',
      portalLink: portals.operations,
      portalLabel: 'Accéder au Portail Accueil',
      items: [
        {
          title: 'Recherche instantanée à la porte',
          desc: 'Saisie des premières lettres du nom pour retrouver la fiche de l\'invité en une fraction de seconde.',
        },
        {
          title: 'Pointage de l\'émargement en direct',
          desc: 'Validation d\'un geste qui passe le convive en statut &ldquo;Présent sur site&rdquo; pour toute l\'équipe.',
        },
        {
          title: 'Synchronisation multi-portes sans doublon',
          desc: 'Gestion fluide de plusieurs hôtesses et accès simultanés sans risque de double pointage.',
        },
      ],
    },
    {
      id: 'suivre',
      num: '04',
      role: 'Pilotage & Rapport',
      title: 'Suivre & Analyser',
      desc: 'Gardez la maîtrise de la fréquentation en temps réel et disposez d\'un bilan clair.',
      portalLink: portals.organizer,
      portalLabel: 'Consulter les Statistiques',
      items: [
        {
          title: 'Jauge de présence en direct',
          desc: 'Visualisation de l\'affluence et du pourcentage de remplissage de la salle au cours de la réception.',
        },
        {
          title: 'Bilan d\'émargement après clôture',
          desc: 'Export et consultation claire des présents, excusés et non-venus pour les débriefings d\'organisation.',
        },
      ],
    },
  ];

  return (
    <main className="w-full py-12 md:py-20 bg-white">
      <div className="mx-auto w-full max-w-[1440px] px-4 sm:px-6 lg:px-8 2xl:px-12 space-y-16 md:space-y-24">

        {/* Header */}
        <div className="max-w-4xl space-y-6">
          <div className="flex items-center gap-2 text-xs font-semibold text-[#5a45fe] uppercase tracking-wider">
            <span>CATALOGUE FONCTIONNEL</span>
            <span aria-hidden="true" className="text-gray-300">·</span>
            <span className="text-gray-500 font-normal">Vue d&apos;ensemble complète</span>
          </div>

          <h1 className="text-3xl sm:text-4xl lg:text-5xl font-extrabold text-gray-900 tracking-tight leading-tight">
            Toutes les fonctionnalités pensées pour la réalité du terrain.
          </h1>

          <p className="text-base sm:text-lg text-gray-600 leading-relaxed max-w-2xl">
            HappiGuest réunit dans un même écosystème les fonctionnalités nécessaires à chaque étape d&apos;une réception réussie à Kolwezi.
          </p>
        </div>

        {/* 4 Stages: Open Editorial Rows (Zero cards) */}
        <div className="divide-y divide-gray-200">
          {sections.map(sec => (
            <div key={sec.id} id={sec.id} className="py-12 first:pt-0 last:pb-0 grid grid-cols-1 xl:grid-cols-12 gap-8 items-start">

              <div className="lg:col-span-4 space-y-3">
                <div className="flex items-center gap-2 text-xs text-gray-500">
                  <span className="font-mono text-xl font-bold text-[#5a45fe]">{sec.num}</span>
                  <span aria-hidden="true">·</span>
                  <span className="font-medium text-gray-700">{sec.role}</span>
                </div>
                <h2 className="text-2xl font-bold text-gray-900">{sec.title}</h2>
                <p className="text-sm text-gray-600 leading-relaxed">{sec.desc}</p>
                <div className="pt-2">
                  <a
                    href={sec.portalLink}
                    target="_blank"
                    rel="noopener noreferrer"
                    className="inline-flex items-center gap-1.5 text-xs font-semibold text-[#5a45fe] hover:underline"
                  >
                    <span>{sec.portalLabel}</span>
                    <ExternalLink className="w-3.5 h-3.5" />
                  </a>
                </div>
              </div>

              <div className="lg:col-span-8 space-y-4">
                <div className="divide-y divide-gray-100 border-t border-b border-gray-100 text-sm">
                  {sec.items.map((item, idx) => (
                    <div key={idx} className="py-4 grid grid-cols-1 sm:grid-cols-12 gap-2 sm:gap-6 items-baseline">
                      <div className="sm:col-span-4 font-semibold text-gray-900 flex items-start gap-2">
                        <CheckCircle2 className="w-4 h-4 text-emerald-600 shrink-0 mt-0.5" />
                        <span>{item.title}</span>
                      </div>
                      <div className="sm:col-span-8 text-gray-600 pl-6 sm:pl-0 leading-relaxed">
                        {item.desc}
                      </div>
                    </div>
                  ))}
                </div>
              </div>

            </div>
          ))}
        </div>

        {/* Bottom Callout */}
        <div className="pt-8 border-t border-gray-200 flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4">
          <div>
            <div className="text-base font-bold text-gray-900">Besoin d&apos;une démonstration personnalisée ?</div>
            <div className="text-xs text-gray-500">Contactez notre équipe locale à Kolwezi.</div>
          </div>
          <Link
            href="/contact"
            className="px-6 py-3 rounded-xl text-xs sm:text-sm font-semibold text-white bg-[#5a45fe] hover:bg-[#4935e8] transition-colors"
          >
            Planifier un échange
          </Link>
        </div>

      </div>
    </main>
  );
}
