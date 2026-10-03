import type { Metadata } from "next";
import "./globals.css";

export const metadata: Metadata = { title: "HappiGuest — Votre invitation", description: "Répondez simplement à votre invitation HappiGuest.", manifest: "/manifest.webmanifest", icons: { icon: "/happiguest-mark.svg", apple: "/happiguest-mark.svg" } };

export default function RootLayout({ children }: Readonly<{ children: React.ReactNode }>) { return <html lang="fr"><body>{children}</body></html>; }
