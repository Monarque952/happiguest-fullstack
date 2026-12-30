"use client";

import { useCallback, useEffect, useRef, useState } from "react";
import { Alert } from "@/components/ui/alert";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { apiFetch, type AccessDecision, type AccessZone } from "@/lib/api";
import { createRequestId } from "@/lib/utils";

type Detector = { detect(source: HTMLVideoElement): Promise<Array<{ rawValue?: string }>> };

export default function AccessControlPage({ params }: { params: Promise<{ eventId: string }> }) {
  const [eventId, setEventId] = useState<string>();
  const [zones, setZones] = useState<AccessZone[]>([]);
  const [qrContent, setQrContent] = useState("");
  const [persons, setPersons] = useState("1");
  const [decision, setDecision] = useState<AccessDecision>();
  const [error, setError] = useState<string | null>(null);
  const [message, setMessage] = useState<string | null>(null);
  const [zoneName, setZoneName] = useState("");
  const [gateNames, setGateNames] = useState<Record<string, string>>({});
  const [cameraActive, setCameraActive] = useState(false);
  const videoRef = useRef<HTMLVideoElement>(null);
  const streamRef = useRef<MediaStream | null>(null);
  const detectorRef = useRef<Detector | null>(null);

  const loadZones = useCallback(async (id: string) => {
    try { setZones(await apiFetch<AccessZone[]>(`/api/v1/events/${id}/access/zones`, {}, { eventId: id, requestId: createRequestId() })); }
    catch (caught) { setError(caught instanceof Error ? caught.message : "Les zones ne sont pas disponibles."); }
  }, []);

  useEffect(() => { void params.then(({ eventId: id }) => { setEventId(id); void loadZones(id); }); }, [loadZones, params]);
  useEffect(() => () => { streamRef.current?.getTracks().forEach((track) => track.stop()); }, []);

  async function resolveQr() {
    if (!eventId || !qrContent.trim()) return;
    setError(null); setMessage(null);
    try { setDecision(await apiFetch<AccessDecision>(`/api/v1/events/${eventId}/access/resolve-qr`, { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify({ qrContent: qrContent.trim() }) }, { eventId, requestId: createRequestId() })); }
    catch (caught) { setError(caught instanceof Error ? caught.message : "Le QR n’a pas pu être vérifié."); }
  }

  async function admit() {
    if (!eventId || !qrContent.trim() || (!decision?.invitationId && !decision?.ticketId)) return;
    const count = Number(persons);
    if (!Number.isInteger(count) || count < 1) { setError("Le nombre de personnes doit être positif."); return; }
    setError(null); setMessage(null);
    try {
      const result = await apiFetch<Record<string, string | number>>(`/api/v1/events/${eventId}/access/check-in`, { method: "POST", headers: { "Content-Type": "application/json", "Idempotency-Key": crypto.randomUUID() }, body: JSON.stringify({ qrContent: qrContent.trim(), persons: count, deviceId: "organizer-web" }) }, { eventId, requestId: createRequestId() });
      setMessage(`Admission enregistrée : ${result.persons ?? count} personne(s).`); setDecision(undefined); setQrContent("");
    } catch (caught) { setError(caught instanceof Error ? caught.message : "L’admission a échoué."); }
  }

  async function createZone() {
    if (!eventId || !zoneName.trim()) return;
    try { await apiFetch(`/api/v1/events/${eventId}/access/zones`, { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify({ name: zoneName.trim() }) }, { eventId, requestId: createRequestId() }); setZoneName(""); await loadZones(eventId); }
    catch (caught) { setError(caught instanceof Error ? caught.message : "La zone n’a pas pu être créée."); }
  }

  async function createGate(zoneId: string) {
    const name = gateNames[zoneId]?.trim(); if (!eventId || !name) return;
    try { await apiFetch(`/api/v1/events/${eventId}/access/zones/${zoneId}/gates`, { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify({ name }) }, { eventId, requestId: createRequestId() }); setGateNames((current) => ({ ...current, [zoneId]: "" })); await loadZones(eventId); }
    catch (caught) { setError(caught instanceof Error ? caught.message : "La porte n’a pas pu être créée."); }
  }

  async function toggleCamera() {
    if (cameraActive) { streamRef.current?.getTracks().forEach((track) => track.stop()); streamRef.current = null; setCameraActive(false); return; }
    const BarcodeDetectorCtor = (window as unknown as { BarcodeDetector?: new () => Detector }).BarcodeDetector;
    if (!BarcodeDetectorCtor || !navigator.mediaDevices?.getUserMedia || !videoRef.current) { setError("La caméra QR n’est pas disponible dans ce navigateur. Utilisez la saisie manuelle."); return; }
    try {
      const stream = await navigator.mediaDevices.getUserMedia({ video: { facingMode: { ideal: "environment" } }, audio: false });
      streamRef.current = stream; videoRef.current.srcObject = stream; await videoRef.current.play(); detectorRef.current = new BarcodeDetectorCtor(); setCameraActive(true);
      const scan = async () => { if (!videoRef.current || !cameraActive && !streamRef.current) return; const found = await detectorRef.current?.detect(videoRef.current); const value = found?.[0]?.rawValue; if (value) { setQrContent(value); stream.getTracks().forEach((track) => track.stop()); streamRef.current = null; setCameraActive(false); } else window.requestAnimationFrame(() => { void scan(); }); };
      void scan();
    } catch { setError("Accès caméra refusé ou indisponible. Utilisez la saisie manuelle."); }
  }

  return <div className="space-y-10"><div><p className="text-xs font-bold uppercase tracking-[0.2em] text-[var(--accent)]">Opérations terrain</p><h1 className="mt-3 text-3xl font-semibold tracking-tight">Contrôle d’accès</h1><p className="mt-2 text-sm text-[var(--muted)]">Le serveur décide toujours de l’admission. Sans réseau, aucune entrée n’est validée.</p></div>
    {error && <Alert tone="danger">{error}</Alert>}{message && <Alert tone="success">{message}</Alert>}
    <section className="grid gap-8 lg:grid-cols-[minmax(0,1fr)_minmax(18rem,0.8fr)]"><div className="space-y-4 border-y border-[var(--line)] py-6"><h2 className="text-lg font-semibold">Scanner une invitation</h2><video ref={videoRef} className={`aspect-video w-full rounded-2xl bg-[var(--hg-ink)] object-cover ${cameraActive ? "block" : "hidden"}`} aria-label="Lecteur caméra QR" /><div className="flex flex-wrap gap-3"><Button type="button" variant="secondary" onClick={() => void toggleCamera()}>{cameraActive ? "Arrêter la caméra" : "Ouvrir la caméra QR"}</Button></div><label className="block text-sm font-semibold">URL du QR<input className="mt-2 flex h-11 w-full rounded-xl border border-[var(--line)] bg-white px-3 text-sm" value={qrContent} onChange={(event) => setQrContent(event.target.value)} placeholder="https://invite.happinesskolwezi.com/i/..." /></label><div className="flex flex-wrap gap-3"><Button type="button" onClick={() => void resolveQr()} disabled={!qrContent.trim()}>Vérifier le QR</Button><label className="flex items-center gap-2 text-sm text-[var(--muted)]">Personnes<Input className="w-20" type="number" min="1" value={persons} onChange={(event) => setPersons(event.target.value)} /></label></div>{decision && <div className="rounded-2xl border border-[var(--line)] p-5"><p className="text-xs font-bold uppercase tracking-[0.15em] text-[var(--muted)]">Décision serveur</p><p className="mt-2 text-xl font-semibold">{decision.decision === "ADMIT" ? "Admission autorisée" : decision.decision === "REVIEW" ? "Vérification requise" : "Admission refusée"}</p><p className="mt-1 text-sm text-[var(--muted)]">{decision.displayName ?? "Invitation"} · {decision.remainingCount ?? 0} place(s) restante(s)</p>{decision.reason && <p className="mt-3 text-sm text-[var(--muted)]">{decision.reason}</p>}{decision.decision === "ADMIT" && <Button className="mt-4" type="button" onClick={() => void admit()}>Confirmer l’admission</Button>}</div>}</div>
      <div className="border-y border-[var(--line)] py-6"><h2 className="text-lg font-semibold">Zones et portes</h2><p className="mt-1 text-sm text-[var(--muted)]">Préparez les points d’accès de cet événement.</p><div className="mt-4 flex gap-2"><Input value={zoneName} onChange={(event) => setZoneName(event.target.value)} placeholder="Nouvelle zone" /><Button type="button" onClick={() => void createZone()}>Ajouter</Button></div><div className="mt-6 space-y-4">{zones.map((zone) => <div key={zone.id} className="rounded-2xl border border-[var(--line)] p-4"><div className="flex items-center justify-between gap-3"><p className="font-semibold">{zone.name}</p><span className="text-xs text-[var(--muted)]">{zone.status}</span></div><ul className="mt-3 space-y-2 text-sm text-[var(--muted)]">{zone.gates.map((gate) => <li key={gate.id}>{gate.name} · {gate.status}</li>)}</ul><div className="mt-3 flex gap-2"><Input value={gateNames[zone.id] ?? ""} onChange={(event) => setGateNames((current) => ({ ...current, [zone.id]: event.target.value }))} placeholder="Nouvelle porte" /><Button type="button" variant="secondary" onClick={() => void createGate(zone.id)}>Ajouter</Button></div></div>)}</div></div></section>
  </div>;
}
