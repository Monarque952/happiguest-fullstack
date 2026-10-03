'use client';

import React, { useState } from 'react';
import Link from 'next/link';
import { ArrowRight, CheckCircle2, ExternalLink, QrCode, Smartphone, Users, Zap, Calendar, MapPin } from 'lucide-react';
import { portals } from '@/lib/portals';

export function BrandSpotlight() {
  const [activeSpace, setActiveSpace] = useState<'organizer' | 'operations' | 'guest'>('guest');

  const spaces = [
    { id: 'organizer', label: '01. Espace Organisateur', role: 'Préparer & Piloter' },
    { id: 'operations', label: '02. Espace Opérations', role: 'Rechercher & Accueillir' },
    { id: 'guest', label: '03. Espace Invité', role: 'Consulter & Répondre' },
  ];

  return (
    <section className="py-16 md:py-24 bg-slate-50/50 border-b border-gray-100">
      <div className="mx-auto w-full max-w-[1440px] px-4 sm:px-6 lg:px-8 2xl:px-12">

        {/* Segmented Selection Bar */}
        <div className="flex items-center gap-2 border-b border-gray-200 pb-3 mb-10 overflow-x-auto">
          {spaces.map(space => (
            <button
              key={space.id}
              onClick={() => setActiveSpace(space.id as any)}
              className={`px-4 py-2 text-sm font-semibold rounded-lg transition-all whitespace-nowrap ${
                activeSpace === space.id
                  ? 'bg-white text-gray-900 shadow-sm border border-gray-200/80'
                  : 'text-gray-500 hover:text-gray-900 hover:bg-gray-100/60'
              }`}
            >
              <span>{space.label}</span>
              <span className="text-xs text-gray-400 font-normal ml-2 hidden sm:inline">· {space.role}</span>
            </button>
          ))}
        </div>

        {/* 2-Column Presentation */}
        <div className="grid grid-cols-1 xl:grid-cols-12 gap-10 2xl:gap-14 items-center">

          {/* Left Column: Context & Highlights */}
          <div className="xl:col-span-6 min-w-0 space-y-6">
            <div className="text-xs font-semibold text-[#5a45fe] uppercase tracking-wider">
              {activeSpace === 'organizer' && 'Espace de préparation & pilotage'}
              {activeSpace === 'operations' && 'Portail terrain équipes d\'accueil'}
              {activeSpace === 'guest' && 'Expérience convive & RSVP'}
            </div>

            <h2 className="text-2xl sm:text-3xl lg:text-4xl font-extrabold text-gray-900 tracking-tight leading-snug">
              {activeSpace === 'organizer' && 'Gérez vos invités et préparez votre événement avec méthode.'}
              {activeSpace === 'operations' && 'Donnez à votre équipe d\'accueil une information claire au moment du passage.'}
              {activeSpace === 'guest' && 'Offrez à vos invités une invitation claire et une réponse simple.'}
            </h2>

            <p className="text-sm sm:text-base text-gray-600 leading-relaxed">
              {activeSpace === 'organizer' && (
                'Configurez les informations essentielles de votre réception, associez votre liste d\'invités et consultez les réponses reçues depuis l\'espace organisateur.'
              )}
              {activeSpace === 'operations' && (
                'L\'équipe d\'accueil dispose d\'un portail mobile pour rechercher un invité, vérifier son statut et enregistrer son arrivée dans la liste de l\'événement.'
              )}
              {activeSpace === 'guest' && (
                'Vos invités ouvrent leur lien personnel sur smartphone, retrouvent les informations de l\'événement et indiquent simplement s\'ils seront présents.'
              )}
            </p>

            {/* Feature Points */}
            <div className="space-y-3 pt-2">
              {activeSpace === 'organizer' && (
                <>
                  <div className="flex items-center gap-3 text-xs sm:text-sm text-gray-700">
                    <CheckCircle2 className="w-4 h-4 text-[#5a45fe] shrink-0" />
                    <span>Création d&apos;invitations nominatives individualisées</span>
                  </div>
                  <div className="flex items-center gap-3 text-xs sm:text-sm text-gray-700">
                    <CheckCircle2 className="w-4 h-4 text-[#5a45fe] shrink-0" />
                    <span>Gestion des catégories d&apos;invités (VIP, Délégations, Protocole)</span>
                  </div>
                  <div className="flex items-center gap-3 text-xs sm:text-sm text-gray-700">
                    <CheckCircle2 className="w-4 h-4 text-[#5a45fe] shrink-0" />
                    <span>Suivi des réponses reçues dans l&apos;espace organisateur</span>
                  </div>
                </>
              )}

              {activeSpace === 'operations' && (
                <>
                  <div className="flex items-center gap-3 text-xs sm:text-sm text-gray-700">
                    <CheckCircle2 className="w-4 h-4 text-emerald-600 shrink-0" />
                    <span>Recherche par nom ou référence d&apos;invitation</span>
                  </div>
                  <div className="flex items-center gap-3 text-xs sm:text-sm text-gray-700">
                    <CheckCircle2 className="w-4 h-4 text-emerald-600 shrink-0" />
                    <span>Validation d&apos;entrée en un geste sans ralentir le flux</span>
                  </div>
                  <div className="flex items-center gap-3 text-xs sm:text-sm text-gray-700">
                    <CheckCircle2 className="w-4 h-4 text-emerald-600 shrink-0" />
                    <span>Validation explicite de chaque arrivée enregistrée</span>
                  </div>
                </>
              )}

              {activeSpace === 'guest' && (
                <>
                  <div className="flex items-center gap-3 text-xs sm:text-sm text-gray-700">
                    <CheckCircle2 className="w-4 h-4 text-indigo-600 shrink-0" />
                    <span>Consultation depuis un smartphone avec le lien reçu</span>
                  </div>
                  <div className="flex items-center gap-3 text-xs sm:text-sm text-gray-700">
                    <CheckCircle2 className="w-4 h-4 text-indigo-600 shrink-0" />
                    <span>Bouton de confirmation RSVP clair et direct</span>
                  </div>
                  <div className="flex items-center gap-3 text-xs sm:text-sm text-gray-700">
                    <CheckCircle2 className="w-4 h-4 text-indigo-600 shrink-0" />
                    <span>Accès permanent à l&apos;adresse, plan et consignes de l&apos;événement</span>
                  </div>
                </>
              )}
            </div>

            {/* CTAs */}
            <div className="pt-3 flex items-center gap-4">
              {activeSpace === 'organizer' && (
                <>
                  <a
                    href={portals.organizer}
                    target="_blank"
                    rel="noopener noreferrer"
                    className="px-5 py-2.5 text-xs sm:text-sm font-semibold text-white bg-[#5a45fe] rounded-xl hover:bg-[#4935e8] transition-colors flex items-center gap-2"
                  >
                    <span>Ouvrir l&apos;Espace Organisateur</span>
                    <ExternalLink className="w-3.5 h-3.5" />
                  </a>
                  <Link href="/organisateur" className="text-xs sm:text-sm font-semibold text-gray-600 hover:text-gray-900">
                    En savoir plus →
                  </Link>
                </>
              )}

              {activeSpace === 'operations' && (
                <>
                  <a
                    href={portals.operations}
                    target="_blank"
                    rel="noopener noreferrer"
                    className="px-5 py-2.5 text-xs sm:text-sm font-semibold text-white bg-emerald-600 rounded-xl hover:bg-emerald-700 transition-colors flex items-center gap-2"
                  >
                    <span>Ouvrir le Portail Accueil</span>
                    <ExternalLink className="w-3.5 h-3.5" />
                  </a>
                  <Link href="/operations" className="text-xs sm:text-sm font-semibold text-gray-600 hover:text-gray-900">
                    En savoir plus →
                  </Link>
                </>
              )}

              {activeSpace === 'guest' && (
                <>
                  <a
                    href={portals.guest}
                    target="_blank"
                    rel="noopener noreferrer"
                    className="px-5 py-2.5 text-xs sm:text-sm font-semibold text-white bg-indigo-600 rounded-xl hover:bg-indigo-700 transition-colors flex items-center gap-2"
                  >
                    <span>Tester le Portail Invité</span>
                    <ExternalLink className="w-3.5 h-3.5" />
                  </a>
                  <Link href="/invite" className="text-xs sm:text-sm font-semibold text-gray-600 hover:text-gray-900">
                    En savoir plus →
                  </Link>
                </>
              )}
            </div>
          </div>

          {/* Right Column: Interactive UI Representation */}
          <div className="xl:col-span-6 min-w-0 bg-white rounded-2xl border border-gray-200 p-6 shadow-sm">
            {activeSpace === 'organizer' && (
              <div className="space-y-4">
                <div className="flex items-center justify-between pb-3 border-b border-gray-100 text-xs">
                  <span className="font-bold text-gray-900">ORGANISATEUR · VUE FICHE ÉVÉNEMENT</span>
                  <span className="text-[#5a45fe] font-mono">organisateur.happinesskolwezi.com</span>
                </div>
                <div className="space-y-3 text-xs">
                  <div className="p-3 bg-gray-50 rounded-xl space-y-1">
                    <span className="text-[10px] text-gray-400 uppercase font-semibold">Titre de l&apos;événement</span>
                    <div className="font-bold text-gray-900">Célébration Anniversaire d&apos;Entreprise 2026</div>
                  </div>
                  <div className="grid grid-cols-2 gap-3">
                    <div className="p-3 bg-gray-50 rounded-xl space-y-1">
                      <span className="text-[10px] text-gray-400 uppercase font-semibold">Date & Heure</span>
                      <div className="font-medium text-gray-900">18 Nov. 2026 · 18h30</div>
                    </div>
                    <div className="p-3 bg-gray-50 rounded-xl space-y-1">
                      <span className="text-[10px] text-gray-400 uppercase font-semibold">Lieu</span>
                      <div className="font-medium text-gray-900">Kolwezi Club House</div>
                    </div>
                  </div>
                  <div className="p-3 bg-gray-50 rounded-xl space-y-2">
                    <div className="flex justify-between text-[11px]">
                      <span className="text-gray-600">Réponses RSVP reçues</span>
                      <span className="font-bold text-emerald-700">148 / 180 (82%)</span>
                    </div>
                    <div className="w-full bg-gray-200 h-2 rounded-full overflow-hidden">
                      <div className="bg-[#5a45fe] h-full w-[82%]" />
                    </div>
                  </div>
                </div>
              </div>
            )}

            {activeSpace === 'operations' && (
              <div className="space-y-4">
                <div className="flex items-center justify-between pb-3 border-b border-gray-100 text-xs">
                  <span className="font-bold text-gray-900">ACCUEIL TERRAIN · LISTE DE PRÉSENCE</span>
                  <span className="text-emerald-600 font-mono">guest.happinesskolwezi.com</span>
                </div>
                <div className="space-y-2.5 text-xs">
                  <div className="p-3 bg-emerald-50/70 border border-emerald-100 rounded-xl flex items-center justify-between">
                    <div>
                      <div className="font-bold text-gray-900">Hon. Jean-Marc Kalenga</div>
                      <div className="text-[11px] text-gray-500">Délégation Officielle · Table 1</div>
                    </div>
                    <span className="text-[11px] font-bold text-emerald-800 bg-emerald-100 px-2 py-0.5 rounded">
                      Émargé à 19:14
                    </span>
                  </div>
                  <div className="p-3 bg-white border border-gray-200 rounded-xl flex items-center justify-between">
                    <div>
                      <div className="font-bold text-gray-900">Mme Sarah Ilunga</div>
                      <div className="text-[11px] text-gray-500">Partenaire Gold · Table 4</div>
                    </div>
                    <span className="text-[11px] font-medium text-gray-500 bg-gray-100 px-2 py-0.5 rounded">
                      En attente
                    </span>
                  </div>
                  <div className="p-3 bg-white border border-gray-200 rounded-xl flex items-center justify-between">
                    <div>
                      <div className="font-bold text-gray-900">M. Fabrice Mukendi</div>
                      <div className="text-[11px] text-gray-500">Invité d&apos;Honneur · Invitation nominative</div>
                    </div>
                    <span className="text-[11px] font-medium text-gray-500 bg-gray-100 px-2 py-0.5 rounded">
                      En attente
                    </span>
                  </div>
                </div>
              </div>
            )}

            {activeSpace === 'guest' && (
              <div className="space-y-4">
                <div className="flex items-center justify-between pb-3 border-b border-gray-100 text-xs">
                  <span className="font-bold text-gray-900">INVITÉ · INVITATION DIGITALE</span>
                  <span className="text-indigo-600 font-mono">invite.happinesskolwezi.com</span>
                </div>
                <div className="p-4 bg-gradient-to-br from-slate-900 to-indigo-950 text-white rounded-xl space-y-3">
                  <div className="flex justify-between text-[11px] text-indigo-300 font-mono">
                    <span>INVITATION NOMINATIVE</span>
                    <span>HG-2026-884</span>
                  </div>
                  <div>
                    <div className="text-base font-bold">Soirée de Gala des Bâtisseurs</div>
                    <div className="text-xs text-indigo-200">Monsieur & Madame Kanyinda</div>
                  </div>
                  <div className="pt-2 border-t border-white/10 flex items-center justify-between text-xs">
                    <span className="text-emerald-400 font-medium">✓ Réponse confirmée</span>
                    <span className="text-indigo-200">Informations de l&apos;événement</span>
                  </div>
                </div>
              </div>
            )}
          </div>

        </div>

      </div>
    </section>
  );
}
