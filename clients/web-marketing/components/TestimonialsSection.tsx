'use client';

import React from 'react';
import Link from 'next/link';
import { CheckCircle2, ArrowRight } from 'lucide-react';

export function TestimonialsSection() {
  return (
    <section className="py-16 md:py-24 bg-white border-b border-gray-100">
      <div className="mx-auto w-full max-w-[1440px] px-4 sm:px-6 lg:px-8 2xl:px-12">

        {/* Header */}
        <div className="max-w-3xl space-y-3 mb-12 md:mb-16">
          <div className="text-xs font-bold uppercase tracking-wider text-[#5a45fe]">
            IMPACT & BÉNÉFICES OPÉRATIONNELS
          </div>

          <h2 className="text-2xl sm:text-3xl lg:text-4xl font-extrabold text-gray-900 tracking-tight leading-tight">
            Pourquoi les trois acteurs de votre événement y gagnent.
          </h2>

          <p className="text-sm sm:text-base text-gray-600 leading-relaxed">
            Un événement réussi ne se résume pas à envoyer un carton d&apos;invitation. C&apos;est la fluidité continue entre ceux qui planifient, ceux qui accueillent et ceux qui sont reçus.
          </p>
        </div>

        {/* 3 Roles Matrix */}
        <div className="grid grid-cols-1 md:grid-cols-3 divide-y md:divide-y-0 md:divide-x divide-gray-200/80 rounded-2xl border border-gray-200/80 bg-slate-50/30 overflow-hidden">

          {/* Role 1: L'Organisateur */}
          <div className="p-6 sm:p-8 space-y-6 flex flex-col justify-between">
            <div className="space-y-4">
              <div className="flex items-center justify-between text-xs text-gray-500">
                <span className="font-mono text-[#5a45fe] font-bold">01. RÔLE</span>
                <span className="font-medium">Planification & Pilotage</span>
              </div>
              <h3 className="text-xl font-bold text-gray-900">L&apos;Organisateur</h3>
              <p className="text-sm text-gray-600 leading-relaxed">
                Fini les tableaux éparpillés et les relances manuelles par message. Vous centralisez vos listes, suivez les confirmations en temps réel et préparez les arrivées en toute confiance.
              </p>
              <ul className="text-xs text-gray-700 space-y-2 pt-2 border-t border-gray-200/70">
                <li className="flex items-center gap-2">
                  <CheckCircle2 className="w-3.5 h-3.5 text-emerald-600 shrink-0" />
                  <span>Centralisation des données de l&apos;événement</span>
                </li>
                <li className="flex items-center gap-2">
                  <CheckCircle2 className="w-3.5 h-3.5 text-emerald-600 shrink-0" />
                  <span>Visibilité continue sur les réponses en direct</span>
                </li>
                <li className="flex items-center gap-2">
                  <CheckCircle2 className="w-3.5 h-3.5 text-emerald-600 shrink-0" />
                  <span>Délégation sereine à l&apos;équipe terrain</span>
                </li>
              </ul>
            </div>
            <div className="pt-2">
              <Link href="/organisateur" className="inline-flex items-center gap-1.5 text-xs font-semibold text-[#5a45fe] hover:underline group">
                <span>Découvrir l&apos;espace organisateur</span>
                <ArrowRight className="w-3.5 h-3.5 group-hover:translate-x-0.5 transition-transform" />
              </Link>
            </div>
          </div>

          {/* Role 2: L'Équipe d'Accueil */}
          <div className="p-6 sm:p-8 space-y-6 flex flex-col justify-between">
            <div className="space-y-4">
              <div className="flex items-center justify-between text-xs text-gray-500">
                <span className="font-mono text-emerald-600 font-bold">02. RÔLE</span>
                <span className="font-medium">Accueil & Opérations</span>
              </div>
              <h3 className="text-xl font-bold text-gray-900">L&apos;Équipe Accueil & Opérations</h3>
              <p className="text-sm text-gray-600 leading-relaxed">
                À l&apos;entrée, chaque seconde compte. Les hôtesses et hôtes disposent d&apos;une interface mobile claire pour retrouver un invité en un instant et valider son accès sans stress.
              </p>
              <ul className="text-xs text-gray-700 space-y-2 pt-2 border-t border-gray-200/70">
                <li className="flex items-center gap-2">
                  <CheckCircle2 className="w-3.5 h-3.5 text-emerald-600 shrink-0" />
                  <span>Recherche ultra-rapide par nom ou référence</span>
                </li>
                <li className="flex items-center gap-2">
                  <CheckCircle2 className="w-3.5 h-3.5 text-emerald-600 shrink-0" />
                  <span>Zéro doute sur le statut de confirmation</span>
                </li>
                <li className="flex items-center gap-2">
                  <CheckCircle2 className="w-3.5 h-3.5 text-emerald-600 shrink-0" />
                  <span>Émargement fluide sans bouchons à l&apos;entrée</span>
                </li>
              </ul>
            </div>
            <div className="pt-2">
              <Link href="/operations" className="inline-flex items-center gap-1.5 text-xs font-semibold text-emerald-700 hover:underline group">
                <span>Découvrir le portail opérations</span>
                <ArrowRight className="w-3.5 h-3.5 group-hover:translate-x-0.5 transition-transform" />
              </Link>
            </div>
          </div>

          {/* Role 3: L'Invité */}
          <div className="p-6 sm:p-8 space-y-6 flex flex-col justify-between">
            <div className="space-y-4">
              <div className="flex items-center justify-between text-xs text-gray-500">
                <span className="font-mono text-indigo-600 font-bold">03. RÔLE</span>
                <span className="font-medium">Participation & RSVP</span>
              </div>
              <h3 className="text-xl font-bold text-gray-900">L&apos;Invité</h3>
              <p className="text-sm text-gray-600 leading-relaxed">
                Une invitation soignée donne le ton de l&apos;événement. L&apos;invité consulte tous les détails essentiels, confirme sa venue en un geste et est reconnu immédiatement à son arrivée.
              </p>
              <ul className="text-xs text-gray-700 space-y-2 pt-2 border-t border-gray-200/70">
                <li className="flex items-center gap-2">
                  <CheckCircle2 className="w-3.5 h-3.5 text-emerald-600 shrink-0" />
                  <span>Lien personnel sans création de compte</span>
                </li>
                <li className="flex items-center gap-2">
                  <CheckCircle2 className="w-3.5 h-3.5 text-emerald-600 shrink-0" />
                  <span>Détails pratiques à portée de main</span>
                </li>
                <li className="flex items-center gap-2">
                  <CheckCircle2 className="w-3.5 h-3.5 text-emerald-600 shrink-0" />
                  <span>Accueil personnalisé et valorisant</span>
                </li>
              </ul>
            </div>
            <div className="pt-2">
              <Link href="/invite" className="inline-flex items-center gap-1.5 text-xs font-semibold text-indigo-600 hover:underline group">
                <span>Découvrir l&apos;expérience invité</span>
                <ArrowRight className="w-3.5 h-3.5 group-hover:translate-x-0.5 transition-transform" />
              </Link>
            </div>
          </div>

        </div>

      </div>
    </section>
  );
}
