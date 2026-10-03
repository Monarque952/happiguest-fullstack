import type { Metadata } from 'next';
import { Plus_Jakarta_Sans, Outfit } from 'next/font/google';
import './globals.css';
import { Navbar } from '@/components/Navbar';
import { Footer } from '@/components/Footer';
import { ThemeProvider } from '@/lib/ThemeContext';

const plusJakartaSans = Plus_Jakarta_Sans({
  subsets: ['latin'],
  weight: ['400', '500', '600', '700', '800'],
  variable: '--font-sans',
  display: 'swap',
});

const outfit = Outfit({
  subsets: ['latin'],
  weight: ['500', '600', '700', '800', '900'],
  variable: '--font-display',
  display: 'swap',
});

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

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="fr" className={`${plusJakartaSans.variable} ${outfit.variable} scroll-smooth font-sans`}>
      <body suppressHydrationWarning className="min-h-screen bg-white text-gray-900 antialiased flex flex-col font-sans">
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
