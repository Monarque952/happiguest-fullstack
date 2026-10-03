'use client';

import React, { useState } from 'react';
import Link from 'next/link';
import { usePathname } from 'next/navigation';
import { ChevronDown, Menu, X, ExternalLink, Users, CalendarCheck, ShieldCheck, QrCode, ArrowRight, Sparkles } from 'lucide-react';
import { portals } from '@/lib/portals';

export function Navbar() {
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);
  const [activeDropdown, setActiveDropdown] = useState<string | null>(null);
  const pathname = usePathname();

  const toggleDropdown = (name: string) => {
    setActiveDropdown(prev => (prev === name ? null : name));
  };

  const closeAll = () => {
    setActiveDropdown(null);
    setMobileMenuOpen(false);
  };

  return (
    <header className="sticky top-0 z-50 bg-white/95 backdrop-blur-md border-b border-[#eef0f4] transition-all">
      <div className="w-full px-4 sm:px-8 lg:px-12 xl:px-16 2xl:px-20 h-20 flex items-center justify-between">
        
        {/* Brand Zone */}
        <div className="flex items-center gap-8">
          <Link href="/" onClick={closeAll} className="flex items-center gap-2.5 group">
            <span className="w-9 h-9 rounded-full bg-[#5a45fe] flex items-center justify-center text-white shadow-md shadow-[#5a45fe]/30 group-hover:scale-105 transition-transform">
              <span className="w-3.5 h-3.5 rounded-full bg-white animate-pulse" />
            </span>
            <div className="flex flex-col">
              <span className="text-2xl font-bold tracking-tight text-[#171725] font-sans">
                HappiGuest
              </span>
              <span className="text-[10px] text-gray-400 font-medium -mt-1 tracking-wider uppercase">
                happinesskolwezi.com
              </span>
            </div>
          </Link>

          {/* Nav Links (Desktop) */}
          <nav className="hidden xl:flex items-center gap-1 xl:gap-2">
            
            {/* Link: Accueil */}
            <Link
              href="/"
              onClick={closeAll}
              className={`px-3 py-2 text-sm font-medium rounded-md transition-colors ${
                pathname === '/' ? 'text-[#5a45fe] font-semibold' : 'text-[#444655] hover:text-[#171725]'
              }`}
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
                className={`flex items-center gap-1.5 px-3 py-2 text-sm font-medium rounded-md transition-colors ${
                  pathname.startsWith('/solution') || pathname === '/organisateur' || pathname === '/operations' || pathname === '/invite'
                    ? 'text-[#5a45fe] font-semibold'
                    : 'text-[#444655] hover:text-[#171725]'
                }`}
              >
                <span>Solution</span>
                <ChevronDown className={`w-3.5 h-3.5 transition-transform duration-200 ${activeDropdown === 'solution' ? 'rotate-180 text-[#5a45fe]' : 'text-gray-400'}`} />
              </button>

              {activeDropdown === 'solution' && (
                <div className="absolute top-full left-0 w-84 p-3 bg-white rounded-2xl shadow-xl border border-gray-100 animate-in fade-in zoom-in-95 duration-150">
                  <div className="text-[11px] font-semibold uppercase tracking-wider text-gray-400 px-3 py-1.5">
                    L&apos;écosystème en 3 volets
                  </div>
                  <div className="space-y-1">
                    <Link
                      href="/solution"
                      onClick={closeAll}
                      className="flex items-start gap-3 p-2.5 rounded-xl hover:bg-[#f6f5ff] transition-colors group"
                    >
                      <div className="w-8 h-8 rounded-lg bg-[#eeebff] text-[#5a45fe] flex items-center justify-center shrink-0">
                        <Sparkles className="w-4 h-4" />
                      </div>
                      <div>
                        <div className="text-sm font-semibold text-gray-900 group-hover:text-[#5a45fe]">Vue d&apos;ensemble</div>
                        <div className="text-xs text-gray-500">Comprendre comment HappiGuest relie votre événement</div>
                      </div>
                    </Link>

                    <Link
                      href="/organisateur"
                      onClick={closeAll}
                      className="flex items-start gap-3 p-2.5 rounded-xl hover:bg-[#f6f5ff] transition-colors group"
                    >
                      <div className="w-8 h-8 rounded-lg bg-indigo-50 text-indigo-600 flex items-center justify-center shrink-0">
                        <Users className="w-4 h-4" />
                      </div>
                      <div>
                        <div className="text-sm font-semibold text-gray-900 group-hover:text-[#5a45fe]">Espace Organisateur</div>
                        <div className="text-xs text-gray-500">Préparer, gérer les invitations et la liste d&apos;invités</div>
                      </div>
                    </Link>

                    <Link
                      href="/operations"
                      onClick={closeAll}
                      className="flex items-start gap-3 p-2.5 rounded-xl hover:bg-[#f6f5ff] transition-colors group"
                    >
                      <div className="w-8 h-8 rounded-lg bg-emerald-50 text-emerald-600 flex items-center justify-center shrink-0">
                        <QrCode className="w-4 h-4" />
                      </div>
                      <div>
                        <div className="text-sm font-semibold text-gray-900 group-hover:text-[#5a45fe]">Opérations & Accueil terrain</div>
                        <div className="text-xs text-gray-500">Contrôle d&apos;accès, émargement et présence en direct</div>
                      </div>
                    </Link>

                    <Link
                      href="/invite"
                      onClick={closeAll}
                      className="flex items-start gap-3 p-2.5 rounded-xl hover:bg-[#f6f5ff] transition-colors group"
                    >
                      <div className="w-8 h-8 rounded-lg bg-purple-50 text-purple-600 flex items-center justify-center shrink-0">
                        <CalendarCheck className="w-4 h-4" />
                      </div>
                      <div>
                        <div className="text-sm font-semibold text-gray-900 group-hover:text-[#5a45fe]">Expérience Invité</div>
                        <div className="text-xs text-gray-500">Ouverture d&apos;invitation, RSVP et informations clés</div>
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
              className={`px-3 py-2 text-sm font-medium rounded-md transition-colors ${
                pathname === '/fonctionnalites' ? 'text-[#5a45fe] font-semibold' : 'text-[#444655] hover:text-[#171725]'
              }`}
            >
              Fonctionnalités
            </Link>

            {/* Link: Modèles & Usages */}
            <Link
              href="/modeles"
              onClick={closeAll}
              className={`px-3 py-2 text-sm font-medium rounded-md transition-colors ${
                pathname === '/modeles' ? 'text-[#5a45fe] font-semibold' : 'text-[#444655] hover:text-[#171725]'
              }`}
            >
              Modèles & Usages
            </Link>

            {/* Portails Directs Dropdown */}
            <div 
              className="relative"
              onMouseEnter={() => setActiveDropdown('portals')}
              onMouseLeave={() => setActiveDropdown(null)}
            >
              <button 
                onClick={() => toggleDropdown('portals')}
                className="flex items-center gap-1.5 px-3 py-2 text-sm font-medium text-[#444655] hover:text-[#171725] rounded-md transition-colors"
              >
                <span>Accès Portails</span>
                <ChevronDown className={`w-3.5 h-3.5 transition-transform duration-200 ${activeDropdown === 'portals' ? 'rotate-180 text-[#5a45fe]' : 'text-gray-400'}`} />
              </button>

              {activeDropdown === 'portals' && (
                <div className="absolute top-full left-0 w-80 p-3 bg-white rounded-2xl shadow-xl border border-gray-100 animate-in fade-in zoom-in-95 duration-150">
                  <div className="text-[11px] font-semibold uppercase tracking-wider text-gray-400 px-3 py-1.5">
                    Portails opérationnels HappiGuest
                  </div>
                  <div className="space-y-1">
                    <a
                      href={portals.organizer}
                      target="_blank"
                      rel="noopener noreferrer"
                      className="flex items-center justify-between p-2.5 rounded-xl hover:bg-[#f6f5ff] transition-colors group"
                    >
                      <div>
                        <div className="text-sm font-semibold text-gray-900 group-hover:text-[#5a45fe]">Portail Organisateur</div>
                        <div className="text-xs text-gray-500">guest.happinesskolwezi.com/organizer</div>
                      </div>
                      <ExternalLink className="w-3.5 h-3.5 text-gray-400 group-hover:text-[#5a45fe]" />
                    </a>

                    <a
                      href={portals.operations}
                      target="_blank"
                      rel="noopener noreferrer"
                      className="flex items-center justify-between p-2.5 rounded-xl hover:bg-[#f6f5ff] transition-colors group"
                    >
                      <div>
                        <div className="text-sm font-semibold text-gray-900 group-hover:text-[#5a45fe]">Portail Accueil & Opérations</div>
                        <div className="text-xs text-gray-500">guest.happinesskolwezi.com</div>
                      </div>
                      <ExternalLink className="w-3.5 h-3.5 text-gray-400 group-hover:text-[#5a45fe]" />
                    </a>

                    <a
                      href={portals.guest}
                      target="_blank"
                      rel="noopener noreferrer"
                      className="flex items-center justify-between p-2.5 rounded-xl hover:bg-[#f6f5ff] transition-colors group"
                    >
                      <div>
                        <div className="text-sm font-semibold text-gray-900 group-hover:text-[#5a45fe]">Portail Invités</div>
                        <div className="text-xs text-gray-500">invite.happinesskolwezi.com</div>
                      </div>
                      <ExternalLink className="w-3.5 h-3.5 text-gray-400 group-hover:text-[#5a45fe]" />
                    </a>
                  </div>
                </div>
              )}
            </div>

            {/* Link: Contact */}
            <Link
              href="/contact"
              onClick={closeAll}
              className={`px-3 py-2 text-sm font-medium rounded-md transition-colors ${
                pathname === '/contact' ? 'text-[#5a45fe] font-semibold' : 'text-[#444655] hover:text-[#171725]'
              }`}
            >
              Contact
            </Link>
          </nav>
        </div>

        {/* Action Zone (Desktop) */}
        <div className="hidden xl:flex items-center gap-3">
          <a 
            href={portals.guest}
            target="_blank"
            rel="noopener noreferrer"
            className="px-3.5 py-2 text-xs font-semibold text-[#444655] hover:text-[#171725] transition-colors flex items-center gap-1"
          >
            <span>Accès Invité</span>
            <ExternalLink className="w-3 h-3 text-gray-400" />
          </a>

          <a 
            href={portals.operations}
            target="_blank"
            rel="noopener noreferrer"
            className="px-4 py-2.5 text-xs font-semibold text-[#171725] bg-white border border-[#d8dce6] rounded-full hover:border-gray-400 hover:bg-gray-50 transition-all shadow-xs flex items-center gap-1.5"
          >
            <span>Accueil Terrain</span>
            <ExternalLink className="w-3 h-3 text-gray-500" />
          </a>
          
          <a 
            href={portals.organizer}
            target="_blank"
            rel="noopener noreferrer"
            className="px-5 py-2.5 text-xs font-semibold text-white bg-[#5a45fe] rounded-full hover:bg-[#4834e0] transition-all shadow-md shadow-[#5a45fe]/25 flex items-center gap-1.5"
          >
            <span>Espace Organisateur</span>
            <ExternalLink className="w-3.5 h-3.5 text-white/90" />
          </a>
        </div>

        {/* Mobile menu button */}
        <div className="xl:hidden flex items-center gap-2">
          <a 
            href={portals.organizer}
            target="_blank"
            rel="noopener noreferrer"
            className="px-3 py-1.5 text-xs font-semibold text-white bg-[#5a45fe] rounded-full flex items-center gap-1"
          >
            <span>Organisateur</span>
            <ExternalLink className="w-3 h-3" />
          </a>
          <button
            onClick={() => setMobileMenuOpen(!mobileMenuOpen)}
            className="p-2 text-gray-700 hover:text-gray-900 focus:outline-none"
            aria-label="Ouvrir le menu de navigation"
          >
            {mobileMenuOpen ? <X className="w-6 h-6" /> : <Menu className="w-6 h-6" />}
          </button>
        </div>

      </div>

      {/* Mobile Drawer */}
      {mobileMenuOpen && (
        <div className="xl:hidden bg-white border-b border-gray-200 px-4 pt-3 pb-6 space-y-4 animate-in slide-in-from-top-4 duration-200 shadow-xl max-h-[85vh] overflow-y-auto">
          <div className="space-y-1">
            <Link 
              href="/" 
              onClick={closeAll}
              className={`block px-3 py-2 text-base font-medium rounded-lg ${
                pathname === '/' ? 'text-[#5a45fe] bg-[#f6f5ff]' : 'text-gray-900 hover:bg-gray-50'
              }`}
            >
              Accueil
            </Link>
            <Link 
              href="/solution" 
              onClick={closeAll}
              className={`block px-3 py-2 text-base font-medium rounded-lg ${
                pathname === '/solution' ? 'text-[#5a45fe] bg-[#f6f5ff]' : 'text-gray-900 hover:bg-gray-50'
              }`}
            >
              La Solution HappiGuest
            </Link>
            <div className="pl-4 space-y-1 border-l-2 border-purple-100 ml-2">
              <Link 
                href="/organisateur" 
                onClick={closeAll}
                className="block px-3 py-1.5 text-sm text-gray-700 hover:text-[#5a45fe]"
              >
                • Espace Organisateur
              </Link>
              <Link 
                href="/operations" 
                onClick={closeAll}
                className="block px-3 py-1.5 text-sm text-gray-700 hover:text-[#5a45fe]"
              >
                • Opérations & Accueil terrain
              </Link>
              <Link 
                href="/invite" 
                onClick={closeAll}
                className="block px-3 py-1.5 text-sm text-gray-700 hover:text-[#5a45fe]"
              >
                • Expérience Invité
              </Link>
            </div>
            <Link 
              href="/fonctionnalites" 
              onClick={closeAll}
              className={`block px-3 py-2 text-base font-medium rounded-lg ${
                pathname === '/fonctionnalites' ? 'text-[#5a45fe] bg-[#f6f5ff]' : 'text-gray-900 hover:bg-gray-50'
              }`}
            >
              Fonctionnalités
            </Link>
            <Link 
              href="/modeles" 
              onClick={closeAll}
              className={`block px-3 py-2 text-base font-medium rounded-lg ${
                pathname === '/modeles' ? 'text-[#5a45fe] bg-[#f6f5ff]' : 'text-gray-900 hover:bg-gray-50'
              }`}
            >
              Modèles & Usages
            </Link>
            <Link 
              href="/contact" 
              onClick={closeAll}
              className={`block px-3 py-2 text-base font-medium rounded-lg ${
                pathname === '/contact' ? 'text-[#5a45fe] bg-[#f6f5ff]' : 'text-gray-900 hover:bg-gray-50'
              }`}
            >
              Contact & Démonstration
            </Link>
          </div>

          <div className="pt-4 border-t border-gray-100 space-y-2">
            <div className="text-xs font-bold uppercase tracking-wider text-gray-400 px-1">
              Accès directs aux portails
            </div>
            <a
              href={portals.organizer}
              target="_blank"
              rel="noopener noreferrer"
              className="w-full py-2.5 px-4 text-xs font-semibold text-white bg-[#5a45fe] rounded-full text-center shadow-md flex items-center justify-center gap-1.5"
            >
              <span>Accéder à l&apos;Espace Organisateur</span>
              <ExternalLink className="w-3.5 h-3.5" />
            </a>
            <a
              href={portals.operations}
              target="_blank"
              rel="noopener noreferrer"
              className="w-full py-2.5 px-4 text-xs font-semibold text-gray-800 bg-gray-100 rounded-full text-center flex items-center justify-center gap-1.5 hover:bg-gray-200"
            >
              <span>Portail Accueil Terrain</span>
              <ExternalLink className="w-3.5 h-3.5 text-gray-500" />
            </a>
            <a
              href={portals.guest}
              target="_blank"
              rel="noopener noreferrer"
              className="w-full py-2.5 px-4 text-xs font-semibold text-purple-700 bg-purple-50 rounded-full text-center flex items-center justify-center gap-1.5 hover:bg-purple-100"
            >
              <span>Portail Invité</span>
              <ExternalLink className="w-3.5 h-3.5 text-purple-600" />
            </a>
          </div>
        </div>
      )}
    </header>
  );
}
