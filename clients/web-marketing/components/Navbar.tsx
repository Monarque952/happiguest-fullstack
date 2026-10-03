'use client';

import React, { useState } from 'react';
import Link from 'next/link';
import { usePathname } from 'next/navigation';
import { ChevronDown, Menu, X, ExternalLink, Users, QrCode, ArrowRight, Sparkles } from 'lucide-react';
import { portals } from '@/lib/portals';
import { useTheme } from '@/lib/ThemeContext';

export function Navbar() {
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);
  const [activeDropdown, setActiveDropdown] = useState<string | null>(null);
  const pathname = usePathname();
  const { currentTheme } = useTheme();

  const toggleDropdown = (name: string) => {
    setActiveDropdown(prev => (prev === name ? null : name));
  };

  const closeAll = () => {
    setActiveDropdown(null);
    setMobileMenuOpen(false);
  };

  return (
    <header className="sticky top-0 z-50 bg-white/95 backdrop-blur-md border-b border-gray-100 transition-all">
      <div className="mx-auto flex h-20 w-full max-w-[1440px] items-center justify-between px-4 sm:px-6 lg:px-8 2xl:px-12">

        {/* Brand Zone */}
        <div className="flex items-center gap-8">
          <Link href="/" onClick={closeAll} className="flex items-center gap-2.5 group">
            <span
              className="w-9 h-9 rounded-xl flex items-center justify-center text-white shadow-sm group-hover:scale-105 transition-transform"
              style={{ backgroundColor: currentTheme.hex }}
            >
              <span className="w-3.5 h-3.5 rounded-full bg-white animate-pulse" />
            </span>
            <div className="flex flex-col">
              <span className="text-2xl font-extrabold tracking-tight text-gray-900 font-display">
                HappiGuest
              </span>
              <span className="text-[10px] text-gray-400 font-medium -mt-1 tracking-wider uppercase font-mono">
                happinesskolwezi.com
              </span>
            </div>
          </Link>

          {/* Nav Links (Desktop) */}
          <nav className="hidden xl:flex items-center gap-1 2xl:gap-2">

            {/* Link: Accueil */}
            <Link
              href="/"
              onClick={closeAll}
              className={`px-3 py-2 text-sm font-medium rounded-lg transition-colors ${
                pathname === '/' ? 'font-semibold text-theme' : 'text-gray-600 hover:text-gray-900'
              }`}
              style={pathname === '/' ? { color: currentTheme.hex } : undefined}
            >
              Accueil
            </Link>

            {/* Solution Dropdown */}
            <div
              className="relative"
              onMouseEnter={() => setActiveDropdown('solution')}
              onMouseLeave={() => setActiveDropdown(null)}
            >
              <button
                onClick={() => toggleDropdown('solution')}
                className={`flex items-center gap-1.5 px-3 py-2 text-sm font-medium rounded-lg transition-colors ${
                  pathname.startsWith('/solution') || pathname === '/organisateur' || pathname === '/operations' || pathname === '/invite'
                    ? 'font-semibold'
                    : 'text-gray-600 hover:text-gray-900'
                }`}
                style={
                  pathname.startsWith('/solution') || pathname === '/organisateur' || pathname === '/operations' || pathname === '/invite'
                    ? { color: currentTheme.hex }
                    : undefined
                }
              >
                <span>Solution</span>
                <ChevronDown className={`w-3.5 h-3.5 transition-transform duration-200 ${activeDropdown === 'solution' ? 'rotate-180' : 'text-gray-400'}`} />
              </button>

              {activeDropdown === 'solution' && (
                <div className="absolute left-0 top-full z-50 w-[min(20rem,calc(100vw-2rem))] p-3 bg-white rounded-2xl shadow-xl border border-gray-100 animate-in fade-in zoom-in-95 duration-150">
                  <div className="text-[11px] font-semibold uppercase tracking-wider text-gray-400 px-3 py-1.5">
                    L&apos;écosystème en 3 volets
                  </div>
                  <div className="space-y-1">
                    <Link
                      href="/solution"
                      onClick={closeAll}
                      className="flex items-start gap-3 p-2.5 rounded-xl hover:bg-gray-50 transition-colors group"
                    >
                      <div
                        className="w-8 h-8 rounded-lg flex items-center justify-center shrink-0"
                        style={{ backgroundColor: `${currentTheme.hex}15`, color: currentTheme.hex }}
                      >
                        <Sparkles className="w-4 h-4" />
                      </div>
                      <div>
                        <div className="text-sm font-semibold text-gray-900 group-hover:text-theme" style={{ color: activeDropdown === 'solution' ? undefined : undefined }}>
                          Vue d&apos;ensemble
                        </div>
                        <div className="text-xs text-gray-500">Comprendre comment HappiGuest relie votre événement</div>
                      </div>
                    </Link>

                    <Link
                      href="/organisateur"
                      onClick={closeAll}
                      className="flex items-start gap-3 p-2.5 rounded-xl hover:bg-gray-50 transition-colors group"
                    >
                      <div
                        className="w-8 h-8 rounded-lg flex items-center justify-center shrink-0"
                        style={{ backgroundColor: `${currentTheme.hex}15`, color: currentTheme.hex }}
                      >
                        <Users className="w-4 h-4" />
                      </div>
                      <div>
                        <div className="text-sm font-semibold text-gray-900">Espace Organisateur</div>
                        <div className="text-xs text-gray-500">Fiches événement, listes d&apos;invités et jauge</div>
                      </div>
                    </Link>

                    <Link
                      href="/operations"
                      onClick={closeAll}
                      className="flex items-start gap-3 p-2.5 rounded-xl hover:bg-gray-50 transition-colors group"
                    >
                      <div className="w-8 h-8 rounded-lg bg-emerald-50 text-emerald-600 flex items-center justify-center shrink-0">
                        <QrCode className="w-4 h-4" />
                      </div>
                      <div>
                        <div className="text-sm font-semibold text-gray-900">Accueil & Opérations</div>
                        <div className="text-xs text-gray-500">Pointage mobile terrain et zéro doublon</div>
                      </div>
                    </Link>

                    <Link
                      href="/invite"
                      onClick={closeAll}
                      className="flex items-start gap-3 p-2.5 rounded-xl hover:bg-gray-50 transition-colors group"
                    >
                      <div
                        className="w-8 h-8 rounded-lg flex items-center justify-center shrink-0"
                        style={{ backgroundColor: `${currentTheme.hex}15`, color: currentTheme.hex }}
                      >
                        <ArrowRight className="w-4 h-4" />
                      </div>
                      <div>
                        <div className="text-sm font-semibold text-gray-900">Portail Invité</div>
                        <div className="text-xs text-gray-500">Invitation mobile, confirmation RSVP et plan</div>
                      </div>
                    </Link>
                  </div>
                </div>
              )}
            </div>

            {/* Link: Fonctionnalités */}
            <Link
              href="/fonctionnalites"
              onClick={closeAll}
              className={`px-3 py-2 text-sm font-medium rounded-lg transition-colors ${
                pathname === '/fonctionnalites' ? 'font-semibold' : 'text-gray-600 hover:text-gray-900'
              }`}
              style={pathname === '/fonctionnalites' ? { color: currentTheme.hex } : undefined}
            >
              Fonctionnalités
            </Link>

            {/* Link: Modèles */}
            <Link
              href="/modeles"
              onClick={closeAll}
              className={`px-3 py-2 text-sm font-medium rounded-lg transition-colors ${
                pathname === '/modeles' ? 'font-semibold' : 'text-gray-600 hover:text-gray-900'
              }`}
              style={pathname === '/modeles' ? { color: currentTheme.hex } : undefined}
            >
              Modèles & Cas
            </Link>

            {/* Link: Contact */}
            <Link
              href="/contact"
              onClick={closeAll}
              className={`px-3 py-2 text-sm font-medium rounded-lg transition-colors ${
                pathname === '/contact' ? 'font-semibold' : 'text-gray-600 hover:text-gray-900'
              }`}
              style={pathname === '/contact' ? { color: currentTheme.hex } : undefined}
            >
              Contact
            </Link>

          </nav>
        </div>

        {/* Right Zone: Primary Action & Direct Portal Access */}
        <div className="hidden xl:flex items-center gap-3">
          <a
            href={portals.organizer}
            target="_blank"
            rel="noopener noreferrer"
            className="px-4 py-2 text-xs font-semibold text-gray-700 bg-gray-50 hover:bg-gray-100 border border-gray-200 rounded-lg transition-colors flex items-center gap-1.5"
          >
            <span>Console Organisateur</span>
            <ExternalLink className="w-3 h-3 text-gray-400" />
          </a>

          <Link
            href="/contact"
            className="px-5 py-2.5 text-xs font-semibold text-white rounded-lg transition-all shadow-xs hover:brightness-110 active:scale-95"
            style={{ backgroundColor: currentTheme.hex }}
          >
            Demander une démo
          </Link>
        </div>

        {/* Mobile Menu Toggle Button */}
        <div className="flex xl:hidden items-center gap-2">
          <button
            onClick={() => setMobileMenuOpen(!mobileMenuOpen)}
            className="p-2 text-gray-700 hover:text-gray-900 focus:outline-none"
            aria-label="Ouvrir le menu"
          >
            {mobileMenuOpen ? <X className="w-6 h-6" /> : <Menu className="w-6 h-6" />}
          </button>
        </div>

      </div>

      {/* Mobile Drawer Menu */}
      {mobileMenuOpen && (
        <div className="xl:hidden max-h-[calc(100dvh-5rem)] overflow-y-auto border-t border-gray-100 bg-white px-4 py-6 space-y-6 shadow-xl animate-in slide-in-from-top-2 duration-200">
          <nav className="space-y-2 text-sm font-medium">
            <Link
              href="/"
              onClick={closeAll}
              className={`block px-3 py-2.5 rounded-lg transition-colors ${
                pathname === '/' ? 'font-semibold text-white' : 'text-gray-700 hover:bg-gray-50'
              }`}
              style={pathname === '/' ? { backgroundColor: currentTheme.hex } : undefined}
            >
              Accueil
            </Link>

            <Link
              href="/solution"
              onClick={closeAll}
              className={`block px-3 py-2.5 rounded-lg transition-colors ${
                pathname === '/solution' ? 'font-semibold text-white' : 'text-gray-700 hover:bg-gray-50'
              }`}
              style={pathname === '/solution' ? { backgroundColor: currentTheme.hex } : undefined}
            >
              La Solution HappiGuest
            </Link>

            <Link
              href="/organisateur"
              onClick={closeAll}
              className={`block px-3 py-2.5 rounded-lg transition-colors ${
                pathname === '/organisateur' ? 'font-semibold text-white' : 'text-gray-700 hover:bg-gray-50'
              }`}
              style={pathname === '/organisateur' ? { backgroundColor: currentTheme.hex } : undefined}
            >
              Espace Organisateur
            </Link>

            <Link
              href="/operations"
              onClick={closeAll}
              className={`block px-3 py-2.5 rounded-lg transition-colors ${
                pathname === '/operations' ? 'font-semibold text-white' : 'text-gray-700 hover:bg-gray-50'
              }`}
              style={pathname === '/operations' ? { backgroundColor: currentTheme.hex } : undefined}
            >
              Opérations & Accueil Terrain
            </Link>

            <Link
              href="/invite"
              onClick={closeAll}
              className={`block px-3 py-2.5 rounded-lg transition-colors ${
                pathname === '/invite' ? 'font-semibold text-white' : 'text-gray-700 hover:bg-gray-50'
              }`}
              style={pathname === '/invite' ? { backgroundColor: currentTheme.hex } : undefined}
            >
              Expérience Invité
            </Link>

            <Link
              href="/fonctionnalites"
              onClick={closeAll}
              className={`block px-3 py-2.5 rounded-lg transition-colors ${
                pathname === '/fonctionnalites' ? 'font-semibold text-white' : 'text-gray-700 hover:bg-gray-50'
              }`}
              style={pathname === '/fonctionnalites' ? { backgroundColor: currentTheme.hex } : undefined}
            >
              Catalogue des Fonctionnalités
            </Link>

            <Link
              href="/modeles"
              onClick={closeAll}
              className={`block px-3 py-2.5 rounded-lg transition-colors ${
                pathname === '/modeles' ? 'font-semibold text-white' : 'text-gray-700 hover:bg-gray-50'
              }`}
              style={pathname === '/modeles' ? { backgroundColor: currentTheme.hex } : undefined}
            >
              Modèles & Cas d&apos;Usage
            </Link>

            <Link
              href="/contact"
              onClick={closeAll}
              className={`block px-3 py-2.5 rounded-lg transition-colors ${
                pathname === '/contact' ? 'font-semibold text-white' : 'text-gray-700 hover:bg-gray-50'
              }`}
              style={pathname === '/contact' ? { backgroundColor: currentTheme.hex } : undefined}
            >
              Contact & Démonstration
            </Link>
          </nav>

          <div className="pt-4 border-t border-gray-100 space-y-3">
            <a
              href={portals.organizer}
              target="_blank"
              rel="noopener noreferrer"
              className="w-full py-3 px-4 text-xs font-semibold text-white rounded-xl flex items-center justify-center gap-2 shadow-xs"
              style={{ backgroundColor: currentTheme.hex }}
            >
              <span>Ouvrir l&apos;Espace Organisateur</span>
              <ExternalLink className="w-3.5 h-3.5" />
            </a>
          </div>
        </div>
      )}
    </header>
  );
}
