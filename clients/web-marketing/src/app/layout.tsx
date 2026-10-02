import type { Metadata } from "next";
import "./globals.css";

export const metadata: Metadata = {
  metadataBase: new URL("https://happinesskolwezi.com"),
  title: { default: "HappiGuest — Un événement qui se vit pleinement", template: "%s — HappiGuest" },
  description: "Préparez vos invitations, accueillez vos invités et gardez une vision claire de votre événement.",
  applicationName: "HappiGuest",
  keywords: ["événement", "invitations", "RSVP", "contrôle d'accès", "HappiGuest"],
  alternates: { canonical: "/" },
  openGraph: {
    type: "website",
    locale: "fr_FR",
    url: "https://happinesskolwezi.com",
    siteName: "HappiGuest",
    title: "Un événement qui se vit pleinement.",
    description: "Une expérience fluide pour les organisateurs, les équipes et les invités.",
  },
  twitter: { card: "summary_large_image", title: "HappiGuest — Un événement qui se vit pleinement", description: "Préparez, accueillez, respirez." },
};

export default function RootLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  return <html lang="fr"><body>{children}</body></html>;
}
