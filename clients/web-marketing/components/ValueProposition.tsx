'use client';

import React from 'react';
import Image from 'next/image';
import Link from 'next/link';
import { ArrowRight, CheckCircle2, ExternalLink } from 'lucide-react';
import { siteAssets, portals } from '@/lib/portals';
import { useTheme } from '@/lib/ThemeContext';

export function ValueProposition() {
  const { currentTheme } = useTheme();

  return (
    <section className="py-16 md:py-24 bg-white border-b border-gray-100">
      <div className="w-full px-4 sm:px-8 lg:px-12 xl:px-16 2xl:px-20">

        {/* Editorial Section Header */}
        <div className="max-w-3xl space-y-3 mb-14 md:mb-18">
          <div
            className="text-xs font-bold uppercase tracking-wider"
            style={{ color: currentTheme.hex }}
          >
            ARCHITECTURE TERRAIN
          </div>
          <h2 className="text-2xl sm:text-3xl lg:text-4xl font-extrabold text-gray-900 tracking-tight leading-tight">
            Trois espaces connectés pour éliminer les zones d&apos;ombre entre la liste et la porte.
          </h2>
          <p className="text-sm sm:text-base text-gray-600 leading-relaxed">
            Plutôt qu&apos;une accumulation d&apos;outils isolés, HappiGuest relie la préparation, la réponse des invités et l&apos;accueil terrain autour d&apos;un même événement.
          </p>
        </div>

        {/* Pure Editorial 3-Column Layout (Zero cards) */}
        <div className="grid grid-cols-1 lg:grid-cols-3 gap-12 lg:gap-10 xl:gap-12">

          {/* Pillar 1: Organisateur */}
          <div className="space-y-6 flex flex-col justify-between pt-6 border-t border-gray-200">
            <div className="space-y-4">
              <div className="flex items-center justify-between text-xs">
                <span
                  className="font-mono text-2xl font-bold"
                  style={{ color: currentTheme.hex }}
                >
                  01
                </span>
                <span className="text-gray-400 font-medium">Préparation & Pilotage</span>
              </div>

              <div className="relative aspect-16/10 w-full overflow-hidden rounded-lg bg-gray-100">
                <Image
                  src={siteAssets.organizerCockpit}
                  alt="Interface Organisateur HappiGuest"
                  fill
                  className="object-cover"
                  referrerPolicy="no-referrer"
                />
              </div>

              <h3 className="text-xl font-bold text-gray-900">
                Espace Organisateur
              </h3>

              <p className="text-sm text-gray-600 leading-relaxed">
                Centralisez les détails de l&apos;événement, organisez votre liste d&apos;invités par catégorie et consultez les réponses reçues.
              </p>

              <div className="space-y-2 text-xs text-gray-600 pt-2">
                <div className="flex items-center gap-2">
                  <CheckCircle2 className="w-3.5 h-3.5 text-emerald-600 shrink-0" />
                  <span>Invitations nominatives à transmettre</span>
                </div>
                <div className="flex items-center gap-2">
                  <CheckCircle2 className="w-3.5 h-3.5 text-emerald-600 shrink-0" />
                  <span>Suivi des réponses et de l&apos;accueil</span>
                </div>
              </div>
            </div>

            <div className="pt-4 flex items-center justify-between text-xs">
              <Link
                href="/organisateur"
                className="font-semibold hover:underline flex items-center gap-1 group"
                style={{ color: currentTheme.hex }}
              >
                <span>Découvrir l&apos;espace organisateur</span>
                <ArrowRight className="w-3.5 h-3.5 group-hover:translate-x-0.5 transition-transform" />
              </Link>
              <a
                href={portals.organizer}
                target="_blank"
                rel="noopener noreferrer"
                className="text-gray-400 hover:text-gray-900 flex items-center gap-1 font-mono text-[11px]"
              >
                <span>Accès direct</span>
                <ExternalLink className="w-3 h-3" />
              </a>
            </div>
          </div>

          {/* Pillar 2: Opérations & Accueil */}
          <div className="space-y-6 flex flex-col justify-between pt-6 border-t border-gray-200">
            <div className="space-y-4">
              <div className="flex items-center justify-between text-xs">
                <span className="font-mono text-2xl font-bold text-emerald-600">02</span>
                <span className="text-gray-400 font-medium">Accueil & Émargement</span>
              </div>

              <div className="relative aspect-16/10 w-full overflow-hidden rounded-lg bg-gray-100">
                <Image
                  src={siteAssets.checkinTablet}
                  alt="Interface Accueil et Pointage Terrain HappiGuest"
                  fill
                  className="object-cover"
                  referrerPolicy="no-referrer"
                />
              </div>

              <h3 className="text-xl font-bold text-gray-900">
                Espace Accueil & Opérations
              </h3>

              <p className="text-sm text-gray-600 leading-relaxed">
                Mettez entre les mains de vos hôtesses et agents à l&apos;entrée un portail clair sur smartphone ou tablette pour rechercher un invité et enregistrer son arrivée.
              </p>

              <div className="space-y-2 text-xs text-gray-600 pt-2">
                <div className="flex items-center gap-2">
                  <CheckCircle2 className="w-3.5 h-3.5 text-emerald-600 shrink-0" />
                  <span>Validation rapide sans application à télécharger</span>
                </div>
                <div className="flex items-center gap-2">
                  <CheckCircle2 className="w-3.5 h-3.5 text-emerald-600 shrink-0" />
                  <span>Une validation explicite des arrivées</span>
                </div>
              </div>
            </div>

            <div className="pt-4 flex items-center justify-between text-xs">
              <Link
                href="/operations"
                className="font-semibold text-emerald-700 hover:underline flex items-center gap-1 group"
              >
                <span>Découvrir le portail opérations</span>
                <ArrowRight className="w-3.5 h-3.5 group-hover:translate-x-0.5 transition-transform" />
              </Link>
              <a
                href={portals.operations}
                target="_blank"
                rel="noopener noreferrer"
                className="text-gray-400 hover:text-gray-900 flex items-center gap-1 font-mono text-[11px]"
              >
                <span>Accès direct</span>
                <ExternalLink className="w-3 h-3" />
              </a>
            </div>
          </div>

          {/* Pillar 3: Expérience Invité */}
          <div className="space-y-6 flex flex-col justify-between pt-6 border-t border-gray-200">
            <div className="space-y-4">
              <div className="flex items-center justify-between text-xs">
                <span
                  className="font-mono text-2xl font-bold"
                  style={{ color: currentTheme.hex }}
                >
                  03
                </span>
                <span className="text-gray-400 font-medium">Expérience & RSVP</span>
              </div>

              <div className="relative aspect-16/10 w-full overflow-hidden rounded-lg bg-gray-100">
                <Image
                  src={siteAssets.guestInvitation}
                  alt="Invitation mobile et réponse RSVP HappiGuest"
                  fill
                  className="object-cover"
                  referrerPolicy="no-referrer"
                />
              </div>

              <h3 className="text-xl font-bold text-gray-900">
                Espace Invité
              </h3>

              <p className="text-sm text-gray-600 leading-relaxed">
                Vos convives reçoivent leur lien d&apos;invitation, consultent les informations publiées pour l&apos;événement et enregistrent leur réponse RSVP.
              </p>

              <div className="space-y-2 text-xs text-gray-600 pt-2">
                <div className="flex items-center gap-2">
                  <CheckCircle2 className="w-3.5 h-3.5 text-emerald-600 shrink-0" />
                  <span>Réponse RSVP simple à enregistrer</span>
                </div>
                <div className="flex items-center gap-2">
                  <CheckCircle2 className="w-3.5 h-3.5 text-emerald-600 shrink-0" />
                  <span>Informations publiques de l&apos;événement</span>
                </div>
              </div>
            </div>

            <div className="pt-4 flex items-center justify-between text-xs">
              <Link
                href="/invite"
                className="font-semibold hover:underline flex items-center gap-1 group"
                style={{ color: currentTheme.hex }}
              >
                <span>Découvrir l&apos;expérience invité</span>
                <ArrowRight className="w-3.5 h-3.5 group-hover:translate-x-0.5 transition-transform" />
              </Link>
              <a
                href={portals.guest}
                target="_blank"
                rel="noopener noreferrer"
                className="text-gray-400 hover:text-gray-900 flex items-center gap-1 font-mono text-[11px]"
              >
                <span>Accès direct</span>
                <ExternalLink className="w-3 h-3" />
              </a>
            </div>
          </div>

        </div>

      </div>
    </section>
  );
}
