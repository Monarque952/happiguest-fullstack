'use client';

import React, { useState } from 'react';
import Link from 'next/link';
import { ArrowRight, Layers, Mail, Users, QrCode, CheckCircle2, Sparkles } from 'lucide-react';

export function FeaturesStage() {
  const [activeStage, setActiveStage] = useState<'all' | 'preparer' | 'inviter' | 'accueillir' | 'suivre'>('all');

  const stageTabs = [
    { id: 'all', label: 'Toutes les étapes' },
    { id: 'preparer', label: '1. Préparer' },
    { id: 'inviter', label: '2. Inviter' },
    { id: 'accueillir', label: '3. Accueillir' },
    { id: 'suivre', label: '4. Suivre' },
  ];

  const features = [
    {
      id: 'f1',
      stage: 'preparer',
      stageLabel: 'Préparer',
      title: 'Fiche d\'événement centralisée',
      desc: 'Centralisez toutes les informations clés : date, lieu, horaires, consignes vestimentaires et accès au même endroit.',
      detail: 'Configuration rapide depuis l\'espace organisateur.',
      icon: Layers,
    },
    {
      id: 'f2',
      stage: 'preparer',
      stageLabel: 'Préparer',
      title: 'Gestion & segmentation des listes',
      desc: 'Organisez vos invités par groupes, catégories ou tables pour préparer une liste claire.',
      detail: 'Catégorisation VIP, famille, partenaires ou délégations.',
      icon: Users,
    },
    {
      id: 'f3',
      stage: 'inviter',
      stageLabel: 'Inviter',
      title: 'Invitations numériques nominatives',
      desc: 'Chaque invité reçoit un lien personnel pour consulter les informations de son événement.',
      detail: 'Lien unique transmissible par message ou e-mail.',
      icon: Mail,
    },
    {
      id: 'f4',
      stage: 'inviter',
      stageLabel: 'Inviter',
      title: 'Réponse RSVP claire',
      desc: 'L\'invité indique s\'il sera présent ou empêché, et sa réponse devient disponible dans l\'espace organisateur.',
      detail: 'Consultation des détails de l\'événement sur mobile.',
      icon: CheckCircle2,
    },
    {
      id: 'f5',
      stage: 'accueillir',
      stageLabel: 'Accueillir',
      title: 'Portail d\'accueil terrain',
      desc: 'Interface dédiée à l\'équipe à l\'entrée : recherche d\'un invité, vérification et enregistrement de l\'arrivée.',
      detail: 'Conçu pour une utilisation sur smartphone ou tablette.',
      icon: QrCode,
    },
    {
      id: 'f6',
      stage: 'suivre',
      stageLabel: 'Suivre',
      title: 'Lecture des réponses et arrivées',
      desc: 'Retrouvez les informations utiles au suivi de l\'événement depuis les espaces prévus pour chaque rôle.',
      detail: 'Une même organisation, trois usages complémentaires.',
      icon: Sparkles,
    },
  ];

  const filteredFeatures = activeStage === 'all'
    ? features
    : features.filter(f => f.stage === activeStage);

  return (
    <section id="features" className="py-16 md:py-24 bg-[#fafbff] border-b border-gray-100">
      <div className="mx-auto w-full max-w-[1440px] px-4 sm:px-6 lg:px-8 2xl:px-12">

        {/* Section Header */}
        <div className="max-w-3xl space-y-3 mb-12">
          <div className="text-xs font-bold uppercase tracking-widest text-[#5a45fe]">
            FONCTIONNALITÉS ESSENTIELLES
          </div>

          <h2 className="text-2xl sm:text-3xl lg:text-4xl font-extrabold text-[#171725] tracking-tight leading-tight">
            Quatre étapes claires pour organiser votre accueil.
          </h2>

          <p className="text-sm sm:text-base text-[#55566b] leading-relaxed">
            Les fonctions essentielles pour préparer l&apos;événement, inviter les bonnes personnes et guider l&apos;accueil le jour J.
          </p>

          <div className="pt-1">
            <Link
              href="/fonctionnalites"
              className="inline-flex items-center gap-1.5 text-xs font-bold text-[#5a45fe] hover:text-[#4834e0] transition-colors group"
            >
              <span>Consulter le catalogue détaillé des fonctionnalités</span>
              <ArrowRight className="w-3.5 h-3.5 group-hover:translate-x-1 transition-transform" />
            </Link>
          </div>
        </div>

        {/* Tab Filters */}
        <div className="flex items-center gap-2 sm:gap-4 border-b border-gray-200 pb-3 mb-10 overflow-x-auto scrollbar-none">
          {stageTabs.map(tab => (
            <button
              key={tab.id}
              onClick={() => setActiveStage(tab.id as any)}
              className={`text-xs sm:text-sm font-semibold whitespace-nowrap pb-3 -mb-3 transition-colors relative ${
                activeStage === tab.id
                  ? 'text-[#5a45fe] border-b-2 border-[#5a45fe]'
                  : 'text-gray-500 hover:text-gray-900'
              }`}
            >
              {tab.label}
            </button>
          ))}
        </div>

        {/* Editorial Feature Matrix without card boxes */}
        <div className="divide-y divide-gray-200/80 bg-white rounded-2xl border border-gray-100 shadow-2xs overflow-hidden">
          {filteredFeatures.map((item) => {
            const Icon = item.icon;
            return (
              <div
                key={item.id}
                className="p-5 sm:p-7 flex flex-col md:flex-row md:items-center justify-between gap-4 sm:gap-6 hover:bg-[#fafaff] transition-colors"
              >
                <div className="flex items-start gap-4">
                  <div className="w-10 h-10 rounded-xl bg-purple-50 text-[#5a45fe] flex items-center justify-center shrink-0 mt-0.5">
                    <Icon className="w-5 h-5" />
                  </div>
                  <div className="space-y-1">
                    <div className="flex items-center gap-2">
                      <span className="text-[10px] font-bold uppercase tracking-wider text-[#5a45fe] bg-purple-100/60 px-2 py-0.5 rounded">
                        {item.stageLabel}
                      </span>
                      <h3 className="text-base sm:text-lg font-bold text-gray-900">
                        {item.title}
                      </h3>
                    </div>
                    <p className="text-xs sm:text-sm text-[#55566b] leading-relaxed max-w-2xl">
                      {item.desc}
                    </p>
                  </div>
                </div>

                <div className="text-xs font-medium text-gray-400 md:text-right shrink-0 pl-14 md:pl-0">
                  {item.detail}
                </div>
              </div>
            );
          })}
        </div>

      </div>
    </section>
  );
}
