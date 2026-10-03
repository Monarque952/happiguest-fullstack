'use client';

import React from 'react';
import Link from 'next/link';
import { ExternalLink, ArrowRight, CheckCircle2 } from 'lucide-react';
import { portals } from '@/lib/portals';
import { useTheme } from '@/lib/ThemeContext';

export function HomeCta() {
  const { currentTheme } = useTheme();

  return (
    <section className="py-16 md:py-24 bg-slate-900 text-white border-t border-slate-800">
      <div className="mx-auto w-full max-w-[1440px] px-4 sm:px-6 lg:px-8 2xl:px-12">
        <div className="max-w-4xl space-y-8">

          <div className="space-y-3">
            <span
              className="text-xs font-mono uppercase tracking-wider font-semibold"
              style={{ color: currentTheme.hex }}
            >
              PRÊT À CONNECTER VOTRE ÉVÉNEMENT ?
            </span>
            <h2 className="text-3xl sm:text-4xl lg:text-5xl font-extrabold text-white tracking-tight leading-tight">
              Préparez un accueil plus lisible pour votre équipe.
            </h2>
            <p className="text-base sm:text-lg text-slate-300 leading-relaxed max-w-2xl">
              Que vous prépariez un gala d&apos;entreprise, une réception privée ou un événement protocolaire à Kolwezi, HappiGuest vous aide à garder le fil entre l&apos;invitation, les réponses et l&apos;accueil.
            </p>
          </div>

          <div className="flex flex-wrap items-center gap-4 pt-2">
            <a
              href={portals.organizer}
              target="_blank"
              rel="noopener noreferrer"
              className="px-7 py-3.5 text-sm font-semibold text-slate-950 bg-white hover:bg-slate-100 rounded-xl transition-all flex items-center gap-2 shadow-sm hover:scale-[1.01]"
            >
              <span>Accéder à l&apos;Espace Organisateur</span>
              <ExternalLink className="w-4 h-4" />
            </a>

            <Link
              href="/contact"
              className="px-7 py-3.5 text-sm font-semibold text-white bg-slate-800 hover:bg-slate-700 border border-slate-700 rounded-xl transition-colors flex items-center gap-2"
            >
              <span>Demander un accompagnement</span>
              <ArrowRight className="w-4 h-4 text-slate-400" />
            </Link>
          </div>

          <div className="flex flex-wrap items-center gap-6 text-xs text-slate-400 pt-4 border-t border-slate-800">
            <span className="flex items-center gap-2">
              <CheckCircle2 className="w-4 h-4 text-emerald-400" />
              Un parcours pensé pour le jour J
            </span>
            <span className="flex items-center gap-2">
              <CheckCircle2 className="w-4 h-4 text-emerald-400" />
              Sans installation d&apos;application
            </span>
            <span className="flex items-center gap-2">
              <CheckCircle2 className="w-4 h-4 text-emerald-400" />
              Un écosystème adapté au terrain
            </span>
          </div>

        </div>
      </div>
    </section>
  );
}
