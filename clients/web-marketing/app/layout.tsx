import type { Metadata } from 'next';
import '@fontsource-variable/plus-jakarta-sans';
import '@fontsource-variable/outfit';
import './globals.css';
import { Navbar } from '@/components/Navbar';
import { Footer } from '@/components/Footer';
import { ThemeProvider } from '@/lib/ThemeContext';
import { siteConfig } from '@/lib/portals';
import { createPageMetadata, siteJsonLd } from '@/lib/seo';

export const metadata: Metadata = {
  ...createPageMetadata({
    title: 'HappiGuest | Écosystème de gestion événementielle',
    description: 'HappiGuest est une plateforme technologique de gestion événementielle qui relie aujourd’hui invités, invitations, RSVP, accueil et contrôle d’accès dans un même écosystème.',
    path: '/',
  }),
  metadataBase: new URL(siteConfig.domain),
};

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="fr" className="scroll-smooth font-sans">
      <body suppressHydrationWarning className="min-h-screen bg-white text-gray-900 antialiased flex flex-col font-sans">
        <script type="application/ld+json" dangerouslySetInnerHTML={{ __html: JSON.stringify(siteJsonLd) }} />
        <ThemeProvider>
          <Navbar />
          <div className="flex-1">
            {children}
          </div>
          <Footer />
        </ThemeProvider>
      </body>
    </html>
  );
}
