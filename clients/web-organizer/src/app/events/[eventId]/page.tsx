"use client";

import { RefreshCw } from "lucide-react";
import { useCallback, useEffect, useState } from "react";
import { Alert } from "@/components/ui/alert";
import { Button } from "@/components/ui/button";
import { Metric } from "@/components/organizer-shell";
import { Skeleton } from "@/components/ui/skeleton";
import { apiFetch, type DashboardStatistics } from "@/lib/api";
import { createRequestId } from "@/lib/utils";
import { useVisibleRefresh } from "@/lib/use-visible-refresh";

export default function EventDashboard({ params }: { params: Promise<{ eventId: string }> }) {
  const [eventId, setEventId] = useState<string>(); const [data, setData] = useState<DashboardStatistics>(); const [error, setError] = useState<string | null>(null); const [loading, setLoading] = useState(true);
  const load = useCallback(async (id: string) => { setError(null); setLoading(true); try { setData(await apiFetch<DashboardStatistics>("/api/v1/statistics/dashboard", {}, { eventId: id, requestId: createRequestId() })); } catch (e) { setError(e instanceof Error ? e.message : "Les statistiques sont indisponibles."); } finally { setLoading(false); } }, []);
  useEffect(() => { void params.then(({ eventId: id }) => { setEventId(id); }); }, [params]);
  useVisibleRefresh(() => eventId ? load(eventId) : undefined, { enabled: Boolean(eventId) });
  if (!eventId || loading && !data) return <div className="space-y-6"><Skeleton className="h-9 w-72" /><div className="grid gap-6 sm:grid-cols-2 lg:grid-cols-4">{[1, 2, 3, 4].map((item) => <Skeleton key={item} className="h-28" />)}</div></div>;
  return <div><div className="mb-10 flex flex-wrap items-end justify-between gap-4"><div><p className="text-xs font-bold uppercase tracking-[0.2em] text-[var(--accent)]">Tableau de bord</p><h1 className="mt-3 text-3xl font-semibold tracking-tight">Votre événement en un coup d’œil</h1><p className="mt-2 text-sm text-[var(--muted)]">Les indicateurs sont fournis par l’API HappiGuest.</p></div><Button variant="secondary" size="sm" onClick={() => void load(eventId)}><RefreshCw size={15} /> Actualiser</Button></div>{error && <Alert tone="danger" className="mb-8"><div className="flex flex-wrap items-center justify-between gap-3"><span>{error}</span><Button variant="secondary" size="sm" onClick={() => void load(eventId)}>Réessayer</Button></div></Alert>} {data && <><div className="grid gap-x-8 gap-y-5 border-y border-[var(--line)] sm:grid-cols-2 lg:grid-cols-4"><Metric label="Invitations" value={data.invitationsTotal} detail="total enregistré" /><Metric label="Personnes attendues" value={data.peopleExpected} detail="capacité planifiée" /><Metric label="Personnes admises" value={data.peopleAdmitted} detail={`${data.peopleRemaining} restantes`} /><Metric label="Tentatives refusées" value={data.refusedAttempts} detail="sur l’événement" /></div><section className="mt-12"><h2 className="text-lg font-semibold">État des invitations</h2><div className="mt-5 grid gap-x-8 gap-y-5 border-y border-[var(--line)] sm:grid-cols-2 lg:grid-cols-4"><Metric label="Actives" value={data.invitationsActive} detail="pas encore utilisées" /><Metric label="Partiellement utilisées" value={data.invitationsPartiallyUsed} detail="à compléter" /><Metric label="Utilisées" value={data.invitationsUsed} detail="capacité atteinte" /><Metric label="Bloquées / annulées" value={data.invitationsBlocked + data.invitationsCancelled} detail="à vérifier" /></div></section></>}</div>;
}
