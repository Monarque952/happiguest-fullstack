import type {Metadata} from 'next';
import './globals.css';
import { Navbar } from '@/components/Navbar';
import { Footer } from '@/components/Footer';

export const metadata: Metadata = {
  title: 'HappiGuest | De l\'invitation à l\'accueil, gardez votre événement connecté',
  description: 'HappiGuest est l\'écosystème événementiel qui relie l\'organisateur, les équipes d\'accueil terrain et les invités en temps réel. Plateforme officielle.',
  metadataBase: new URL('https://happinesskolwezi.com'),
  openGraph: {
    title: 'HappiGuest | Écosystème événementiel connecté',
    description: 'De l\'invitation à l\'accueil, HappiGuest garde votre événement connecté. Reliez organisateur, équipes d\'accueil et invités.',
    url: 'https://happinesskolwezi.com',
    siteName: 'HappiGuest',
    locale: 'fr_FR',
    type: 'website',
  },
  twitter: {
    card: 'summary_large_image',
    title: 'HappiGuest | De l\'invitation à l\'accueil',
    description: 'De l\'invitation à l\'accueil, HappiGuest garde votre événement connecté.',
  },
};

export default function RootLayout({children}: {children: React.ReactNode}) {
  return (
    <html lang="fr" className="scroll-smooth">
      <body suppressHydrationWarning className="min-h-screen bg-white text-[#171725] antialiased selection:bg-[#5a45fe]/15 selection:text-[#5a45fe] flex flex-col">
        <Navbar />
        <div className="flex-1">
          {children}
        </div>
        <Footer />
      </body>
    </html>
  );
}
