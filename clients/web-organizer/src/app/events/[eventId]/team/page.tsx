import { EmptyState } from "@/components/organizer-shell";
import { UsersRound } from "lucide-react";

export default function TeamPage() { return <div><div className="mb-8"><p className="text-xs font-bold uppercase tracking-[0.2em] text-[var(--accent)]">Collaboration</p><h1 className="mt-3 text-3xl font-semibold tracking-tight">Équipe événementielle</h1><p className="mt-2 text-sm text-[var(--muted)]">Les membres et leurs autorisations sont pilotés par l’API.</p></div><EmptyState icon={<UsersRound size={22} />} title="Gestion d’équipe en préparation" description="La lecture du membership événementiel est cadrée. Les mutations d’équipe seront activées après validation des permissions du backend." /></div>; }
