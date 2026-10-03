'use client';

import React, { useState } from 'react';
import Link from 'next/link';
import {
  ArrowRight,
  CheckCircle2,
  MapPin,
  Palette,
  ExternalLink,
  Clock,
  Zap
} from 'lucide-react';
import { portals } from '@/lib/portals';
import { useTheme } from '@/lib/ThemeContext';

export function Hero() {
  const { currentTheme, setThemeById, themeOptions } = useTheme();
  const [activeTab, setActiveTab] = useState<'invite' | 'operations' | 'organizer'>('invite');
  const [rsvpConfirmed, setRsvpConfirmed] = useState(false);
  const [checkedInCount, setCheckedInCount] = useState(84);
  const [rsvpTotalCount, setRsvpTotalCount] = useState(136);

  const handleRsvpToggle = () => {
    if (!rsvpConfirmed) {
      setRsvpConfirmed(true);
      setRsvpTotalCount(prev => prev + 1);
    } else {
      setRsvpConfirmed(false);
      setRsvpTotalCount(prev => prev - 1);
    }
  };

  const handleManualCheckIn = () => {
    setCheckedInCount(prev => Math.min(prev + 1, rsvpTotalCount));
  };

  return (
    <section className="relative overflow-hidden pt-8 pb-16 md:pt-14 md:pb-24 bg-white border-b border-gray-100">
      {/* Dynamic atmospheric ambient glow matching current active theme color */}
      <div
        className="absolute -top-24 right-0 -z-10 w-[720px] h-[600px] opacity-25 blur-3xl pointer-events-none transition-all duration-700"
        style={{
          background: `radial-gradient(circle, ${currentTheme.hex} 0%, rgba(255,255,255,0) 70%)`
        }}
      />

      <div className="mx-auto w-full max-w-[1440px] px-4 sm:px-6 lg:px-8 2xl:px-12">
        <div className="grid grid-cols-1 xl:grid-cols-12 gap-10 2xl:gap-14 items-center">

          {/* Left Column: Core Value & Call To Actions */}
          <div className="xl:col-span-6 space-y-6 2xl:space-y-8">

            {/* Meta Kicker */}
            <div className="flex items-center gap-2 text-xs font-semibold text-gray-500">
              <span
                className="inline-block w-2.5 h-2.5 rounded-full transition-colors duration-300"
                style={{ backgroundColor: currentTheme.hex }}
              />
              <span className="text-gray-900 font-medium tracking-tight">Écosystème Événementiel Connecté</span>
              <span aria-hidden="true">·</span>
              <span className="font-mono text-gray-400">Kolwezi & RDC</span>
            </div>

            {/* Main Headline */}
            <h1 className="max-w-3xl text-4xl sm:text-5xl 2xl:text-[56px] font-extrabold text-gray-900 tracking-tight leading-[1.08]">
              De l&apos;invitation à l&apos;accueil, gardez votre événement connecté.
            </h1>

            {/* Description */}
            <p className="text-base sm:text-lg text-gray-600 leading-relaxed max-w-xl">
              Une même base d&apos;information accompagne la préparation, la réponse des invités et l&apos;accueil sur le terrain. Chaque rôle dispose de son propre espace, avec les informations utiles au bon moment.
            </p>

            {/* Primary Action Row */}
            <div className="pt-2 flex flex-col sm:flex-row items-stretch sm:items-center gap-3">
              <a
                href={portals.organizer}
                target="_blank"
                rel="noopener noreferrer"
                className="inline-flex items-center justify-center gap-2 px-7 py-3.5 text-sm font-semibold text-white rounded-xl transition-all shadow-sm hover:shadow-md hover:brightness-105 active:scale-[0.99]"
                style={{ backgroundColor: currentTheme.hex }}
              >
                <span>Accéder à l&apos;Espace Organisateur</span>
                <ExternalLink className="w-4 h-4" />
              </a>

              <Link
                href="/solution"
                className="inline-flex items-center justify-center gap-2 px-6 py-3.5 text-sm font-semibold text-gray-800 bg-gray-50 hover:bg-gray-100 border border-gray-200 rounded-xl transition-colors"
              >
                <span>Explorer la solution</span>
                <ArrowRight className="w-4 h-4 text-gray-400" />
              </Link>
            </div>

            {/* Clean Portals Ribbon */}
            <div className="pt-4 border-t border-gray-100">
              <div className="text-xs font-semibold text-gray-400 uppercase tracking-wider mb-2.5">
                Les 3 espaces du parcours HappiGuest
              </div>
              <div className="grid grid-cols-1 sm:grid-cols-3 gap-2">
                <a
                  href={portals.organizer}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="p-3 rounded-lg border border-gray-200/70 hover:border-gray-300 bg-white hover:bg-gray-50/50 transition-colors block group"
                >
                  <div className="flex items-center justify-between text-xs font-bold text-gray-900 group-hover:text-theme">
                    <span>1. Organisateur</span>
                    <ExternalLink className="w-3 h-3 text-gray-400" />
                  </div>
                  <div className="text-[11px] text-gray-500 mt-0.5">Préparation & listes</div>
                </a>

                <a
                  href={portals.operations}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="p-3 rounded-lg border border-gray-200/70 hover:border-gray-300 bg-white hover:bg-gray-50/50 transition-colors block group"
                >
                  <div className="flex items-center justify-between text-xs font-bold text-gray-900 group-hover:text-emerald-600">
                    <span>2. Opérations</span>
                    <ExternalLink className="w-3 h-3 text-gray-400" />
                  </div>
                  <div className="text-[11px] text-gray-500 mt-0.5">Recherche et accueil</div>
                </a>

                <a
                  href={portals.guest}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="p-3 rounded-lg border border-gray-200/70 hover:border-gray-300 bg-white hover:bg-gray-50/50 transition-colors block group"
                >
                  <div className="flex items-center justify-between text-xs font-bold text-gray-900 group-hover:text-theme">
                    <span>3. Invité</span>
                    <ExternalLink className="w-3 h-3 text-gray-400" />
                  </div>
                  <div className="text-[11px] text-gray-500 mt-0.5">Invitation et réponse</div>
                </a>
              </div>
            </div>

          </div>

          {/* Right Column: Live Interactive Ecosystem Simulator */}
          <div className="xl:col-span-6 min-w-0">
            <div className="bg-slate-900 text-white rounded-2xl p-5 sm:p-7 shadow-2xl border border-slate-800 space-y-5">

              {/* Simulator Header & Tab Switcher */}
              <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3 pb-3 border-b border-slate-800">
                <div className="flex items-center gap-2">
                  <div className="flex gap-1.5">
                    <span className="w-3 h-3 rounded-full bg-rose-500/80 inline-block" />
                    <span className="w-3 h-3 rounded-full bg-amber-500/80 inline-block" />
                    <span className="w-3 h-3 rounded-full bg-emerald-500/80 inline-block" />
                  </div>
                  <span className="text-xs font-mono text-slate-400 pl-2">happiguest-interactive-demo</span>
                </div>

                {/* Segmented Control for 3 Views */}
                <div className="flex items-center gap-1 p-1 bg-slate-800/80 rounded-lg">
                  <button
                    onClick={() => setActiveTab('invite')}
                    className={`px-2.5 py-1 text-xs font-medium rounded-md transition-colors ${
                      activeTab === 'invite'
                        ? 'bg-white text-slate-950 shadow-xs'
                        : 'text-slate-300 hover:text-white'
                    }`}
                  >
                    Vue Invité
                  </button>
                  <button
                    onClick={() => setActiveTab('operations')}
                    className={`px-2.5 py-1 text-xs font-medium rounded-md transition-colors ${
                      activeTab === 'operations'
                        ? 'bg-white text-slate-950 shadow-xs'
                        : 'text-slate-300 hover:text-white'
                    }`}
                  >
                    Vue Accueil
                  </button>
                  <button
                    onClick={() => setActiveTab('organizer')}
                    className={`px-2.5 py-1 text-xs font-medium rounded-md transition-colors ${
                      activeTab === 'organizer'
                        ? 'bg-white text-slate-950 shadow-xs'
                        : 'text-slate-300 hover:text-white'
                    }`}
                  >
                    Vue Cockpit
                  </button>
                </div>
              </div>

              {/* View Content Area */}
              <div className="min-h-[290px] flex flex-col justify-between">

                {/* 1. VUE INVITE */}
                {activeTab === 'invite' && (
                  <div className="space-y-4 animate-in fade-in duration-200">
                    <div className="p-4 rounded-xl bg-slate-800/50 border border-slate-700/60 space-y-3">
                      <div className="flex items-center justify-between">
                        <span className="text-[11px] font-mono text-slate-400">INVITATION NOMINATIVE</span>
                        <span
                          className="text-xs font-bold"
                          style={{ color: currentTheme.hex }}
                        >
                          TABLE 04 · VIP
                        </span>
                      </div>
                      <div>
                        <h4 className="text-lg font-bold text-white">Gala Annuel de la Renaissance Kolwezi</h4>
                        <p className="text-xs text-slate-300 mt-0.5">Vendredi 24 Octobre 2026 · Salle Manika Prestige</p>
                      </div>
                      <div className="flex items-center gap-4 text-xs text-slate-300 pt-2 border-t border-slate-700/50">
                        <span className="flex items-center gap-1.5">
                          <Clock className="w-3.5 h-3.5 text-slate-400" /> 19:30 Accueil
                        </span>
                        <span className="flex items-center gap-1.5">
                          <MapPin className="w-3.5 h-3.5 text-slate-400" /> Av. Laurent Kabila, Kolwezi
                        </span>
                      </div>
                    </div>

                    {/* Interactive RSVP Action */}
                    <div className="p-4 rounded-xl bg-slate-800/90 border border-slate-700 flex flex-col sm:flex-row items-center justify-between gap-3">
                      <div>
                        <div className="text-xs font-semibold text-white">Votre réponse RSVP</div>
                        <div className="text-[11px] text-slate-400">
                          {rsvpConfirmed ? 'Vous avez confirmé votre présence !' : 'Confirmez en un geste votre venue'}
                        </div>
                      </div>
                      <button
                        onClick={handleRsvpToggle}
                        className={`px-4 py-2 text-xs font-bold rounded-lg transition-all flex items-center gap-2 ${
                          rsvpConfirmed
                            ? 'bg-emerald-500 text-white shadow-sm'
                            : 'bg-white text-slate-900 hover:bg-slate-100'
                        }`}
                      >
                        <CheckCircle2 className="w-4 h-4" />
                        <span>{rsvpConfirmed ? 'Présence confirmée' : 'Je confirme ma présence'}</span>
                      </button>
                    </div>
                  </div>
                )}

                {/* 2. VUE OPERATIONS (Accueil terrain) */}
                {activeTab === 'operations' && (
                  <div className="space-y-4 animate-in fade-in duration-200">
                    <div className="p-4 rounded-xl bg-slate-800/50 border border-slate-700/60 space-y-3">
                      <div className="flex items-center justify-between text-xs">
                        <span className="font-mono text-emerald-400">PORTAL GUEST · PORTE A</span>
                        <span className="font-mono text-slate-300">SYNCHRO ACTIVE</span>
                      </div>
                      <div className="grid grid-cols-2 gap-3">
                        <div className="p-3 bg-slate-800 rounded-lg">
                          <div className="text-xs text-slate-400">Émargés sur site</div>
                          <div className="text-2xl font-bold font-mono text-white tabular-nums">{checkedInCount}</div>
                        </div>
                        <div className="p-3 bg-slate-800 rounded-lg">
                          <div className="text-xs text-slate-400">Attendus (RSVP)</div>
                          <div className="text-2xl font-bold font-mono text-emerald-400 tabular-nums">{rsvpTotalCount}</div>
                        </div>
                      </div>
                    </div>

                    {/* Check-in Trigger */}
                    <div className="p-4 rounded-xl bg-slate-800/90 border border-slate-700 flex items-center justify-between">
                      <div>
                        <div className="text-xs font-semibold text-white">Émarger un invité à la porte</div>
                        <div className="text-[11px] text-slate-400">Enregistrer une arrivée dans la liste</div>
                      </div>
                      <button
                        onClick={handleManualCheckIn}
                        className="px-4 py-2 text-xs font-bold bg-emerald-500 hover:bg-emerald-400 text-white rounded-lg transition-colors flex items-center gap-1.5"
                      >
                        <Zap className="w-3.5 h-3.5" />
                        <span>Pointer une entrée</span>
                      </button>
                    </div>
                  </div>
                )}

                {/* 3. VUE ORGANISATEUR (Dashboard cockpit) */}
                {activeTab === 'organizer' && (
                  <div className="space-y-4 animate-in fade-in duration-200">
                    <div className="p-4 rounded-xl bg-slate-800/50 border border-slate-700/60 space-y-3">
                      <div className="flex items-center justify-between text-xs">
                        <span
                          className="font-mono font-bold"
                          style={{ color: currentTheme.hex }}
                        >
                          TABLEAU DE BORD ORGANISATEUR
                        </span>
                      <span className="text-xs font-bold text-slate-300">VUE D&apos;EXEMPLE : PRÉSENCES</span>
                      </div>

                      {/* Gauge Bar */}
                      <div className="w-full bg-slate-800 h-3 rounded-full overflow-hidden p-0.5 border border-slate-700">
                        <div
                          className="h-full rounded-full transition-all duration-500"
                          style={{
                            width: `${(checkedInCount / 150) * 100}%`,
                            backgroundColor: currentTheme.hex
                          }}
                        />
                      </div>

                      <div className="flex items-center justify-between text-xs text-slate-300 pt-1">
                        <span>Invités confirmés: <strong className="text-white tabular-nums">{rsvpTotalCount}</strong></span>
                        <span>Présents à l&apos;intérieur: <strong className="text-white tabular-nums">{checkedInCount}</strong></span>
                      </div>
                    </div>

                    <div className="p-3 bg-slate-800/90 rounded-xl border border-slate-700 flex items-center justify-between text-xs">
                      <span className="text-slate-300">Lien direct d&apos;administration :</span>
                      <a
                        href={portals.organizer}
                        target="_blank"
                        rel="noopener noreferrer"
                        className="text-xs font-semibold hover:text-white flex items-center gap-1"
                        style={{ color: currentTheme.hex }}
                      >
                        <span>Ouvrir l&apos;Espace</span>
                        <ExternalLink className="w-3 h-3" />
                      </a>
                    </div>
                  </div>
                )}

                {/* Bottom Color Selector Palette (Saves across entire site and remembers choice) */}
                <div className="pt-3 border-t border-slate-800 flex flex-col sm:flex-row sm:items-center justify-between gap-2 text-xs text-slate-400">
                  <div className="flex items-center gap-2">
                    <Palette className="w-3.5 h-3.5" style={{ color: currentTheme.hex }} />
                    <span>Couleur du thème global (mémorisé) :</span>
                  </div>
                  <div className="flex items-center gap-2.5 sm:gap-3">
                    {themeOptions.map(theme => (
                      <button
                        key={theme.id}
                        onClick={() => setThemeById(theme.id)}
                        title={`${theme.name} (Appliquer à tout le site)`}
                        aria-pressed={currentTheme.id === theme.id}
                        className={`w-8 h-8 flex items-center justify-center rounded-full transition-all focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-white/80 focus-visible:ring-offset-2 focus-visible:ring-offset-slate-900 ${
                          currentTheme.id === theme.id
                            ? 'scale-125 ring-2 ring-white ring-offset-2 ring-offset-slate-900 shadow-md'
                            : 'opacity-70 hover:opacity-100 hover:scale-110'
                        }`}
                        aria-label={`Choisir le thème ${theme.name}`}
                      >
                        <span
                          aria-hidden="true"
                          className="block w-5 h-5 rounded-full"
                          style={{ backgroundColor: theme.hex }}
                        />
                      </button>
                    ))}
                  </div>
                </div>

              </div>

            </div>
          </div>

        </div>
      </div>
    </section>
  );
}
