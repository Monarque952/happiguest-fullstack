import type { LucideIcon } from "lucide-react";
import { BarChart3, CalendarDays, Clock3, ClipboardList, Mail, QrCode, Settings, ShoppingBag, Table2, UserCircle, UsersRound } from "lucide-react";

export interface OrganizerNavItem {
  href: string;
  label: string;
  description: string;
  icon: LucideIcon;
}

export function getOrganizerAccountNavItems(): OrganizerNavItem[] {
  return [
    { href: "/events", label: "Vos événements", description: "Choisir un événement", icon: CalendarDays },
    { href: "/commerce", label: "Commandes", description: "Offres et paiements", icon: ShoppingBag },
    { href: "/profile", label: "Mon profil", description: "Compte et sécurité", icon: UserCircle },
  ];
}

export function getOrganizerNavItems(eventId: string): OrganizerNavItem[] {
  return [
    { href: `/events/${eventId}`, label: "Vue d’ensemble", description: "Les indicateurs de l’événement", icon: BarChart3 },
    { href: `/events/${eventId}/invitations`, label: "Invitations", description: "Invités et états d’accès", icon: Mail },
    { href: `/events/${eventId}/tables`, label: "Tables", description: "Capacités et affectations", icon: Table2 },
    { href: `/events/${eventId}/team`, label: "Équipe", description: "Membres et autorisations", icon: UsersRound },
    { href: `/events/${eventId}/planning`, label: "Planning", description: "Sessions et lieux", icon: Clock3 },
    { href: `/events/${eventId}/tickets`, label: "Billetterie", description: "Catégories, commandes et accès", icon: ClipboardList },
    { href: `/events/${eventId}/operations`, label: "Opérations", description: "Tâches, prestataires et ressources", icon: ClipboardList },
    { href: `/events/${eventId}/reservations`, label: "Réservations", description: "Capacité des ressources", icon: ClipboardList },
    { href: `/events/${eventId}/access`, label: "Contrôle d’accès", description: "Scanner et portiques", icon: QrCode },
    { href: `/events/${eventId}/settings`, label: "Paramètres", description: "Configuration de l’événement", icon: Settings },
  ];
}

export function isOrganizerNavItemActive(item: OrganizerNavItem, pathname: string): boolean {
  if (/^\/events\/[^/]+$/.test(item.href)) return pathname === item.href;
  return pathname === item.href || pathname.startsWith(`${item.href}/`);
}
