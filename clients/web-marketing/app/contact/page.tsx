import type { Metadata } from 'next';
import { DemoFormSection } from '@/components/DemoFormSection';
import { ExternalLink, Globe, MapPin } from 'lucide-react';
import { portals, siteConfig } from '@/lib/portals';

export const metadata: Metadata = {
  title: 'Contact & Démonstration | HappiGuest',
  description: 'Prenez contact avec l\'équipe HappiGuest pour organiser votre prochain événement à Kolwezi ou demander une démonstration.',
};

export default function ContactPage() {
  return (
    <main className="w-full py-12 md:py-20 bg-white">
      <div className="mx-auto w-full max-w-[1440px] px-4 sm:px-6 lg:px-8 2xl:px-12 space-y-16">

        {/* Unified Demo and Contact Form (Zero card wrappers) */}
        <DemoFormSection standalone />

        {/* Clean Editorial Footnote (Zero card boxes) */}
        <div className="pt-8 border-t border-gray-200">
          <div className="grid grid-cols-1 md:grid-cols-3 gap-8 text-xs text-gray-600">
            <div className="space-y-1.5">
              <span className="font-bold text-gray-900 uppercase tracking-wider text-[11px] block">
                Domaine Officiel
              </span>
              <p className="font-mono text-gray-800">{siteConfig.domain}</p>
              <p className="text-gray-500">Écosystème unifié officiel pour Kolwezi et la RDC.</p>
            </div>

            <div className="space-y-1.5">
              <span className="font-bold text-gray-900 uppercase tracking-wider text-[11px] block">
                Zone d&apos;intervention
              </span>
              <p className="text-gray-800 font-medium">Kolwezi & Province du Lualaba</p>
              <p className="text-gray-500">Réceptions privées, mariages, galas d&apos;entreprise et cérémonies.</p>
            </div>

            <div className="space-y-1.5">
              <span className="font-bold text-gray-900 uppercase tracking-wider text-[11px] block">
                Support & Contact direct
              </span>
              <p className="text-gray-800 font-medium">{siteConfig.contactEmail}</p>
              <p className="text-gray-500">{siteConfig.contactPhone}</p>
            </div>
          </div>
        </div>

      </div>
    </main>
  );
}
