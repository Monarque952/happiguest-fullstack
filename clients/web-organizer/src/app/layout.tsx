import type { Metadata } from "next";
import "./globals.css";

export const metadata: Metadata = {
  title: "HappiGuest — Espace organisateur",
  description: "Préparer et piloter vos événements avec HappiGuest.",
  icons: { icon: "/icon.svg", apple: "/icon.svg" },
};

export default function RootLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  return <html lang="fr"><body>{children}</body></html>;
}
