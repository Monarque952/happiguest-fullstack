import type { Metadata } from 'next';
import './globals.css';
import { QueryProvider } from '@/components/layout/query-provider';
import { AuthProvider } from '@/context/auth-context';
import { EventProvider } from '@/context/event-context';

export const metadata: Metadata = {
  title: "HappiGuest Web - Portail d'Administration et Contrôle d'Accès",
  description:
    "Client web officiel de gestion d'événements, invitations, tables, audit et contrôle d'accès pour HappiGuest.",
  openGraph: {
    title: "HappiGuest Web - Portail d'Administration et Contrôle d'Accès",
    description:
      "Client web officiel de gestion d'événements, invitations, tables, audit et contrôle d'accès pour HappiGuest.",
    type: 'website',
  },
  twitter: {
    card: 'summary_large_image',
    title: "HappiGuest Web - Portail d'Administration et Contrôle d'Accès",
    description:
      "Client web officiel de gestion d'événements, invitations, tables, audit et contrôle d'accès pour HappiGuest.",
  },
};

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="fr" className="h-full">
      <head>
        <script
          dangerouslySetInnerHTML={{
            __html: `
              (function() {
                try {
                  var g = typeof window !== 'undefined' ? window : typeof self !== 'undefined' ? self : globalThis;
                  if (!g) return;
                  var currentFetch = g.fetch;
                  try {
                    Object.defineProperty(g, 'fetch', {
                      get: function() { return currentFetch; },
                      set: function(v) { currentFetch = v; },
                      configurable: true,
                      enumerable: true
                    });
                  } catch (e1) {
                    try {
                      var p = Object.getPrototypeOf(g);
                      if (p) {
                        Object.defineProperty(p, 'fetch', {
                          get: function() { return currentFetch; },
                          set: function(v) { currentFetch = v; },
                          configurable: true,
                          enumerable: true
                        });
                      }
                    } catch (e2) {}
                  }
                } catch (e) {}
              })();
            `,
          }}
        />
      </head>
      <body className="h-full bg-[var(--hg-brand-soft)] antialiased" suppressHydrationWarning>
        <QueryProvider>
          <AuthProvider>
            <EventProvider>{children}</EventProvider>
          </AuthProvider>
        </QueryProvider>
      </body>
    </html>
  );
}
