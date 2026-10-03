'use client';

import React from 'react';
import Link from 'next/link';
import { ExternalLink } from 'lucide-react';
import { portals, siteConfig } from '@/lib/portals';
import { useTheme } from '@/lib/ThemeContext';

export function Footer() {
  const { currentTheme } = useTheme();

  return (
    <footer className="bg-white border-t border-gray-100 pt-16 pb-12 text-sm text-gray-600">
      <div className="mx-auto w-full max-w-[1440px] px-4 sm:px-6 lg:px-8 2xl:px-12">

        {/* Brand Kicker */}
        <div className="pb-10 border-b border-gray-100 flex flex-col md:flex-row items-start md:items-center justify-between gap-6">
          <div className="space-y-1">
            <div className="flex items-center gap-2">
              <span
                className="w-7 h-7 rounded-lg flex items-center justify-center text-white"
                style={{ backgroundColor: currentTheme.hex }}
              >
                <span className="w-2.5 h-2.5 rounded-full bg-white" />
              </span>
              <span className="text-xl font-extrabold tracking-tight text-gray-900 font-display">
                HappiGuest
              </span>
            </div>
            <p className="text-xs text-gray-500 max-w-md">
              {siteConfig.tagline} Reliez l&apos;organisateur, les équipes d&apos;accueil terrain et les invités en temps réel.
            </p>
          </div>

          <div className="flex flex-wrap items-center gap-2 text-xs">
            <span className="text-gray-400 font-medium">Portails disponibles :</span>
            <a
              href={portals.organizer}
              target="_blank"
              rel="noopener noreferrer"
              className="px-3 py-1.5 rounded-lg bg-gray-100 text-gray-700 hover:text-white transition-colors flex items-center gap-1 font-medium hover:bg-theme"
              style={{ '--theme-color-hover': currentTheme.hex } as any}
            >
              <span>Organisateur</span>
              <ExternalLink className="w-3 h-3" />
            </a>
            <a
              href={portals.operations}
              target="_blank"
              rel="noopener noreferrer"
              className="px-3 py-1.5 rounded-lg bg-gray-100 text-gray-700 hover:text-white transition-colors flex items-center gap-1 font-medium hover:bg-theme"
              style={{ '--theme-color-hover': currentTheme.hex } as any}
            >
              <span>Accueil Terrain</span>
              <ExternalLink className="w-3 h-3" />
            </a>
            <a
              href={portals.guest}
              target="_blank"
              rel="noopener noreferrer"
              className="px-3 py-1.5 rounded-lg bg-gray-100 text-gray-700 hover:text-white transition-colors flex items-center gap-1 font-medium hover:bg-theme"
              style={{ '--theme-color-hover': currentTheme.hex } as any}
            >
              <span>Invité</span>
              <ExternalLink className="w-3 h-3" />
            </a>
          </div>
        </div>

        {/* 4 Columns Grid */}
        <div className="grid grid-cols-2 md:grid-cols-4 gap-8 lg:gap-12 py-12">

          {/* Column 1: Écosystème */}
          <div className="space-y-4">
            <h4 className="text-xs font-bold uppercase tracking-wider text-gray-900">
              Écosystème
            </h4>
            <ul className="space-y-2.5 text-xs sm:text-sm">
              <li>
                <Link href="/" className="hover:text-theme transition-colors">
                  Accueil public
                </Link>
              </li>
              <li>
                <Link href="/solution" className="hover:text-theme transition-colors">
                  Présentation de la solution
                </Link>
              </li>
              <li>
                <Link href="/organisateur" className="hover:text-theme transition-colors">
                  Espace Organisateur
                </Link>
              </li>
              <li>
                <Link href="/operations" className="hover:text-theme transition-colors">
                  Opérations & Accueil terrain
                </Link>
              </li>
              <li>
                <Link href="/invite" className="hover:text-theme transition-colors">
                  Expérience & Portail Invité
                </Link>
              </li>
            </ul>
          </div>

          {/* Column 2: Produit & Fonctionnalités */}
          <div className="space-y-4">
            <h4 className="text-xs font-bold uppercase tracking-wider text-gray-900">
              Produit
            </h4>
            <ul className="space-y-2.5 text-xs sm:text-sm">
              <li>
                <Link href="/fonctionnalites" className="hover:text-theme transition-colors">
                  Catalogue des fonctionnalités
                </Link>
              </li>
              <li>
                <Link href="/modeles" className="hover:text-theme transition-colors">
                  Modèles & Cas d&apos;usage
                </Link>
              </li>
              <li>
                <Link href="/fonctionnalites#preparer" className="hover:text-theme transition-colors">
                  Préparation d&apos;événements
                </Link>
              </li>
              <li>
                <Link href="/fonctionnalites#accueillir" className="hover:text-theme transition-colors">
                  Émargement & Contrôle d&apos;accès
                </Link>
              </li>
              <li>
                <Link href="/contact" className="hover:text-theme transition-colors">
                  Demande de démonstration
                </Link>
              </li>
            </ul>
          </div>

          {/* Column 3: Accès Directs Portails */}
          <div className="space-y-4">
            <h4 className="text-xs font-bold uppercase tracking-wider text-gray-900">
              Portails opérationnels
            </h4>
            <ul className="space-y-2.5 text-xs sm:text-sm">
              <li>
                <a
                  href={portals.organizer}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="hover:text-theme transition-colors flex items-center gap-1.5"
                >
                  <span>guest.happinesskolwezi.com/organizer</span>
                  <ExternalLink className="w-3 h-3 text-gray-400" />
                </a>
              </li>
              <li>
                <a
                  href={portals.operations}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="hover:text-theme transition-colors flex items-center gap-1.5"
                >
                  <span>guest.happinesskolwezi.com</span>
                  <ExternalLink className="w-3 h-3 text-gray-400" />
                </a>
              </li>
              <li>
                <a
                  href={portals.guest}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="hover:text-theme transition-colors flex items-center gap-1.5"
                >
                  <span>invite.happinesskolwezi.com</span>
                  <ExternalLink className="w-3 h-3 text-gray-400" />
                </a>
              </li>
              <li>
                <a
                  href="https://happinesskolwezi.com"
                  target="_blank"
                  rel="noopener noreferrer"
                  className="hover:text-theme transition-colors flex items-center gap-1.5 text-gray-400"
                >
                  <span>happinesskolwezi.com</span>
                  <ExternalLink className="w-3 h-3" />
                </a>
              </li>
            </ul>
          </div>

          {/* Column 4: Légal & Contact */}
          <div className="space-y-4">
            <h4 className="text-xs font-bold uppercase tracking-wider text-gray-900">
              Informations & Support
            </h4>
            <ul className="space-y-2.5 text-xs sm:text-sm">
              <li>
                <Link href="/contact" className="hover:text-theme transition-colors">
                  Nous contacter
                </Link>
              </li>
              <li>
                <Link href="/confidentialite" className="hover:text-theme transition-colors">
                  Politique de confidentialité
                </Link>
              </li>
              <li>
                <Link href="/conditions" className="hover:text-theme transition-colors">
                  Conditions d&apos;utilisation
                </Link>
              </li>
            </ul>
            <div className="pt-2 text-xs text-gray-400 font-mono">
              Kolwezi · Province du Lualaba, RDC
            </div>
          </div>

        </div>

        {/* Bottom Bar */}
        <div className="pt-8 border-t border-gray-100 flex flex-col sm:flex-row items-center justify-between gap-4 text-xs text-gray-500">
          <div>
            © {new Date().getFullYear()} HappiGuest · happinesskolwezi.com. Tous droits réservés.
          </div>

          <div className="flex flex-wrap items-center gap-x-4 gap-y-1">
            <Link href="/confidentialite" className="hover:text-gray-900 transition-colors">
              Protection des données
            </Link>
            <span>·</span>
            <Link href="/conditions" className="hover:text-gray-900 transition-colors">
              Conditions générales
            </Link>
            <span>·</span>
            <Link href="/contact" className="hover:text-gray-900 transition-colors">
              Assistance & contact
            </Link>
          </div>
        </div>

      </div>
    </footer>
  );
}
