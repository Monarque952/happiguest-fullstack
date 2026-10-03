'use client';

import React, { useState } from 'react';
import Link from 'next/link';
import { ExternalLink, X, Compass, Mail, Users, QrCode, ArrowRight } from 'lucide-react';
import { portals } from '@/lib/portals';
import { useTheme } from '@/lib/ThemeContext';

export function FloatingWidget() {
  const [isOpen, setIsOpen] = useState(false);
  const { currentTheme } = useTheme();

  return (
    <div className="fixed bottom-6 right-6 z-50">
      {/* Widget Trigger Button */}
      {!isOpen && (
        <button
          onClick={() => setIsOpen(true)}
          className="h-12 px-4 rounded-xl text-white flex items-center gap-2 shadow-xl hover:scale-105 transition-all focus:outline-none text-xs font-semibold"
          style={{ backgroundColor: currentTheme.hex }}
          aria-label="Accès rapide aux portails HappiGuest"
        >
          <Compass className="w-4 h-4" />
          <span className="hidden sm:inline">Portails HappiGuest</span>
        </button>
      )}

      {/* Widget Hub Drawer */}
      {isOpen && (
        <div className="bg-white rounded-2xl shadow-2xl border border-gray-200/90 w-80 overflow-hidden animate-in fade-in zoom-in-95 duration-200 flex flex-col">
          {/* Header */}
          <div
            className="p-4 text-white flex items-center justify-between transition-colors"
            style={{ backgroundColor: currentTheme.hex }}
          >
            <div className="flex items-center gap-2">
              <span className="w-2.5 h-2.5 rounded-full bg-white animate-pulse" />
              <div>
                <div className="font-bold text-sm">Accès Portails HappiGuest</div>
                <div className="text-[11px] opacity-80 font-mono">happinesskolwezi.com</div>
              </div>
            </div>
            <button
              onClick={() => setIsOpen(false)}
              className="p-1 rounded-lg hover:bg-white/20 text-white transition-colors"
              aria-label="Fermer le menu des portails"
            >
              <X className="w-4 h-4" />
            </button>
          </div>

          {/* Links list */}
          <div className="p-3 space-y-1.5 text-xs bg-slate-50/60">
            <a
              href={portals.organizer}
              target="_blank"
              rel="noopener noreferrer"
              className="flex items-center justify-between p-2.5 rounded-xl bg-white border border-gray-100 hover:border-gray-300 transition-all group"
            >
              <div className="flex items-center gap-2.5">
                <div
                  className="w-7 h-7 rounded-lg flex items-center justify-center"
                  style={{ backgroundColor: `${currentTheme.hex}15`, color: currentTheme.hex }}
                >
                  <Users className="w-3.5 h-3.5" />
                </div>
                <div>
                  <div className="font-bold text-gray-900 group-hover:text-theme">Portail Organisateur</div>
                  <div className="text-[10px] text-gray-500">Préparer & inviter</div>
                </div>
              </div>
              <ExternalLink className="w-3.5 h-3.5 text-gray-400" />
            </a>

            <a
              href={portals.operations}
              target="_blank"
              rel="noopener noreferrer"
              className="flex items-center justify-between p-2.5 rounded-xl bg-white border border-gray-100 hover:border-gray-300 transition-all group"
            >
              <div className="flex items-center gap-2.5">
                <div className="w-7 h-7 rounded-lg bg-emerald-50 text-emerald-600 flex items-center justify-center">
                  <QrCode className="w-3.5 h-3.5" />
                </div>
                <div>
                  <div className="font-bold text-gray-900 group-hover:text-emerald-700">Accueil & Opérations</div>
                  <div className="text-[10px] text-gray-500">Émargement terrain</div>
                </div>
              </div>
              <ExternalLink className="w-3.5 h-3.5 text-gray-400 group-hover:text-emerald-600" />
            </a>

            <a
              href={portals.guest}
              target="_blank"
              rel="noopener noreferrer"
              className="flex items-center justify-between p-2.5 rounded-xl bg-white border border-gray-100 hover:border-gray-300 transition-all group"
            >
              <div className="flex items-center gap-2.5">
                <div
                  className="w-7 h-7 rounded-lg flex items-center justify-center"
                  style={{ backgroundColor: `${currentTheme.hex}15`, color: currentTheme.hex }}
                >
                  <ArrowRight className="w-3.5 h-3.5" />
                </div>
                <div>
                  <div className="font-bold text-gray-900 group-hover:text-theme">Portail Invités</div>
                  <div className="text-[10px] text-gray-500">RSVP & informations</div>
                </div>
              </div>
              <ExternalLink className="w-3.5 h-3.5 text-gray-400" />
            </a>
          </div>

          {/* Footer note & Contact */}
          <div className="p-3 bg-white border-t border-gray-100 flex items-center justify-between text-[11px]">
            <Link
              href="/contact"
              onClick={() => setIsOpen(false)}
              className="font-semibold hover:underline flex items-center gap-1"
              style={{ color: currentTheme.hex }}
            >
              <Mail className="w-3 h-3" />
              <span>Nous contacter</span>
            </Link>
            <span className="text-gray-400 font-mono">happinesskolwezi.com</span>
          </div>
        </div>
      )}
    </div>
  );
}
