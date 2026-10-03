import type { Metadata } from 'next';
import Link from 'next/link';
import { ExternalLink, CheckCircle2 } from 'lucide-react';
import { portals } from '@/lib/portals';
import { createPageMetadata } from '@/lib/seo';

export const metadata: Metadata = createPageMetadata({
  title: 'Fonctionnalités de gestion événementielle | HappiGuest',
  description: 'Découvrez les fonctionnalités actuellement disponibles dans HappiGuest pour préparer les invités, recueillir les RSVP, organiser l’accueil et suivre les arrivées.',
  path: '/fonctionnalites',
});

export default function FonctionnalitesPage() {
  const sections = [
    {
      id: 'preparer',
      num: '01',
      role: 'Espace Organisateur',
      title: 'Préparer l\'événement',
      desc: 'Les fonctions utiles pour préparer l\'événement et organiser la liste d\'invités avant le jour J.',
      portalLink: portals.organizer,
      portalLabel: 'Ouvrir l\'Espace Organisateur',
      items: [
        {
          title: 'Fiche d\'événement centralisée',
          desc: 'Titre public, lieu, date limite RSVP et options utiles au parcours invité.',
        },
        {
          title: 'Gestion des listes de convives',
          desc: 'Création d\'invitations individuelles ou de groupe, avec personnes concernées et affectation éventuelle d\'une table.',
        },
        {
          title: 'Préparation des accès nominatifs',
          desc: 'Création de liens individuels associés à chaque invité pour une transmission simple.',
        },
      ],
    },
    {
      id: 'inviter',
      num: '02',
      role: 'Expérience Invité',
      title: 'Inviter & Récolter les RSVP',
      desc: 'Donnez à vos invités une invitation claire, accessible depuis leur téléphone.',
      portalLink: portals.guest,
      portalLabel: 'Tester le Portail Invité',
      items: [
        {
          title: 'Invitation mobile responsive',
          desc: 'Présentation soignée, claire et accessible sur n\'importe quel téléphone sans nécessiter d\'application dédiée.',
        },
        {
          title: 'Confirmation de présence directe',
          desc: 'L\'invité indique s\'il sera présent ou empêché depuis son invitation.',
        },
        {
          title: 'Détails pratiques à portée de main',
          desc: 'Les informations publiées par l\'organisateur sont consultables en ligne depuis le lien reçu.',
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
          title: 'Recherche d\'un invité à la porte',
          desc: 'Saisie du nom ou de la référence pour retrouver la fiche de l\'invité dans la liste.',
        },
        {
          title: 'Enregistrement de l\'arrivée',
          desc: 'Validation d\'un geste qui enregistre l\'arrivée de l\'invité dans la liste de l\'événement.',
        },
        {
          title: 'Une liste commune pour l\'accueil',
          desc: 'L\'équipe travaille à partir de la liste préparée pour l\'événement et confirme chaque arrivée.',
        },
      ],
    },
    {
      id: 'suivre',
      num: '04',
      role: 'Suivi de l\'événement',
      title: 'Suivre & Analyser',
      desc: 'Retrouvez les réponses reçues et les informations utiles pour préparer l\'accueil.',
      portalLink: portals.organizer,
      portalLabel: 'Ouvrir le suivi de l’événement',
      items: [
        {
          title: 'Lecture des réponses reçues',
          desc: 'Consultez les statuts de réponse pour organiser les prochaines étapes de l\'événement.',
        },
        {
          title: 'Suivi de l\'accueil',
          desc: 'Retrouvez les arrivées enregistrées par l\'équipe afin de garder une liste à jour.',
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
            Les fonctionnalités disponibles aujourd’hui pour mieux piloter votre événement.
          </h1>

          <p className="text-base sm:text-lg text-gray-600 leading-relaxed max-w-2xl">
            La version actuelle de HappiGuest réunit les outils nécessaires pour préparer les invités, recueillir leurs réponses, organiser l’accueil et suivre les entrées.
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
