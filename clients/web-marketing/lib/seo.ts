import type { Metadata } from 'next';
import { siteConfig } from '@/lib/portals';

export const publicRoutes = [
  '/',
  '/solution',
  '/fonctionnalites',
  '/modeles',
  '/organisateur',
  '/operations',
  '/invite',
  '/contact',
  '/confidentialite',
  '/conditions',
] as const;

const socialImage = `${siteConfig.domain}/images/hero_event_atmosphere_1790987678356.jpg`;

export function createPageMetadata({ title, description, path }: { title: string; description: string; path: string }): Metadata {
  return {
    title,
    description,
    alternates: { canonical: path },
    openGraph: {
      title,
      description,
      url: path,
      siteName: siteConfig.name,
      locale: 'fr_FR',
      type: 'website',
      images: [{ url: socialImage, width: 1200, height: 630, alt: 'HappiGuest, écosystème événementiel connecté' }],
    },
    twitter: {
      card: 'summary_large_image',
      title,
      description,
      images: [socialImage],
    },
  };
}

export const siteJsonLd = {
  '@context': 'https://schema.org',
  '@graph': [
    {
      '@type': 'Organization',
      '@id': `${siteConfig.domain}/#organization`,
      name: siteConfig.name,
      url: siteConfig.domain,
      logo: `${siteConfig.domain}/brand/happiguest-mark.svg`,
      description: siteConfig.description,
      telephone: siteConfig.contactPhone,
      email: siteConfig.contactEmail,
      areaServed: {
        '@type': 'Place',
        name: 'Kolwezi, province du Lualaba, République démocratique du Congo',
      },
      contactPoint: {
        '@type': 'ContactPoint',
        contactType: 'customer support',
        telephone: siteConfig.contactPhone,
        email: siteConfig.contactEmail,
        availableLanguage: ['fr'],
      },
    },
    {
      '@type': 'WebSite',
      '@id': `${siteConfig.domain}/#website`,
      url: siteConfig.domain,
      name: siteConfig.name,
      description: siteConfig.description,
      inLanguage: 'fr-FR',
      publisher: { '@id': `${siteConfig.domain}/#organization` },
    },
    {
      '@type': 'Service',
      '@id': `${siteConfig.domain}/#service`,
      name: 'Plateforme technologique de gestion et d’orchestration événementielle',
      provider: { '@id': `${siteConfig.domain}/#organization` },
      areaServed: {
        '@type': 'Place',
        name: 'Kolwezi et République démocratique du Congo',
      },
      serviceType: 'Gestion et orchestration technologique d’événements',
    },
  ],
};
