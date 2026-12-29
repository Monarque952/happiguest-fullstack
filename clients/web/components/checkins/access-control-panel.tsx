'use client';

import React, { useCallback, useEffect, useMemo, useState } from 'react';
import {
  CheckCircle2,
  ChevronDown,
  Loader2,
  QrCode,
  RefreshCw,
  ShieldAlert,
  UserCheck,
} from 'lucide-react';
import { accessService } from '@/lib/api/access.service';
import { IdempotencyKeyManager } from '@/lib/api/idempotency';
import { AccessDecision, AccessGate, AccessSession, AccessZone } from '@/types/access.types';
import { QrCameraScanner } from './qr-camera-scanner';
import { AccessRefusalPanel } from './access-refusal-panel';
import { StateError } from '@/components/ui/state-error';

interface AccessControlPanelProps {
  eventId: string;
}

const DEVICE_ID = 'happiguest-web-operations';

export function AccessControlPanel({ eventId }: AccessControlPanelProps) {
  const [zones, setZones] = useState<AccessZone[]>([]);
  const [zoneId, setZoneId] = useState('');
  const [gateId, setGateId] = useState('');
  const [sessions, setSessions] = useState<AccessSession[]>([]);
  const [sessionId, setSessionId] = useState('');
  const [qrInput, setQrInput] = useState('');
  const [decision, setDecision] = useState<AccessDecision | null>(null);
  const [isLoadingZones, setIsLoadingZones] = useState(true);
  const [isResolving, setIsResolving] = useState(false);
  const [isCheckingIn, setIsCheckingIn] = useState(false);
  const [persons, setPersons] = useState(1);
  const [result, setResult] = useState<AccessDecision | null>(null);
  const [showRefusal, setShowRefusal] = useState(false);
  const [error, setError] = useState<unknown>(null);
  const [zonesError, setZonesError] = useState<unknown>(null);
  const [keyManager] = useState(() => new IdempotencyKeyManager());

  const selectedZone = useMemo(
    () => zones.find((zone) => zone.id === zoneId) || null,
    [zones, zoneId]
  );
  const activeGates = selectedZone?.gates.filter((gate) => gate.status === 'ACTIVE') || [];
  const activeSessions = sessions.filter((session) => session.status === 'SCHEDULED');

  const loadZones = useCallback(async () => {
    setIsLoadingZones(true);
    setZonesError(null);
    try {
      const [nextZones, nextSessions] = await Promise.all([
        accessService.getZones(eventId),
        accessService.getSessions(eventId),
      ]);
      const activeZones = nextZones.filter((zone) => zone.status === 'ACTIVE');
      setSessions(nextSessions);
      setZones(activeZones);
      const firstZone = activeZones[0];
      setZoneId((current) => (activeZones.some((zone) => zone.id === current) ? current : firstZone?.id || ''));
      const firstGate = firstZone?.gates.find((gate) => gate.status === 'ACTIVE');
      setGateId((current) => (firstZone?.gates.some((gate) => gate.id === current) ? current : firstGate?.id || ''));
      const firstSession = nextSessions.find((session) => session.status === 'SCHEDULED');
      setSessionId((current) => (nextSessions.some((session) => session.id === current) ? current : firstSession?.id || ''));
    } catch (loadError) {
      setZonesError(loadError);
    } finally {
      setIsLoadingZones(false);
    }
  }, [eventId]);

  useEffect(() => {
    // The effect synchronizes the selected event with the backend access context.
    // eslint-disable-next-line react-hooks/set-state-in-effect
    void loadZones();
  }, [loadZones]);

  const resetScan = () => {
    setDecision(null);
    setResult(null);
    setShowRefusal(false);
    setError(null);
    setQrInput('');
    setPersons(1);
    keyManager.reset();
  };

  const resolve = async (rawQr: string) => {
    if (!rawQr) return;
    setQrInput(rawQr);
    setIsResolving(true);
    setError(null);
    setResult(null);
    setShowRefusal(false);
    try {
      const nextDecision = await accessService.resolveQr(eventId, {
        qrContent: rawQr,
        sessionId: sessionId || null,
        gateId: gateId || null,
      });
      setDecision(nextDecision);
      setPersons(1);
    } catch (resolveError) {
      setError(resolveError);
    } finally {
      setIsResolving(false);
    }
  };

  const submitCheckIn = async () => {
    if (!decision || decision.decision !== 'ADMIT' || !qrInput || persons < 1) return;
    const payload = {
      qrContent: qrInput,
      persons,
      sessionId: sessionId || null,
      gateId: gateId || null,
      deviceId: DEVICE_ID,
    };
    const idempotencyKey = keyManager.getKeyForPayload(payload);
    setIsCheckingIn(true);
    setError(null);
    try {
      const checkIn = await accessService.checkIn(eventId, {
        ...payload,
        clientRequestId: idempotencyKey,
      }, idempotencyKey);
      setResult({
        decision: 'ADMIT',
        displayName: decision.displayName,
        admittedCount: checkIn.admittedCount,
        remainingCount: checkIn.remainingCount,
        reason: 'Admission enregistrée par le serveur.',
      });
      setDecision(null);
      setQrInput('');
    } catch (checkInError) {
      setError(checkInError);
    } finally {
      setIsCheckingIn(false);
    }
  };

  const onZoneChange = (nextZoneId: string) => {
    const nextZone = zones.find((zone) => zone.id === nextZoneId);
    setZoneId(nextZoneId);
    setGateId(nextZone?.gates.find((gate) => gate.status === 'ACTIVE')?.id || '');
    resetScan();
  };

  return (
    <div className="space-y-5">
      <section className="rounded-2xl border border-[var(--hg-line)] bg-white p-4 shadow-[var(--hg-shadow-soft)] sm:p-6" aria-labelledby="access-context-title">
        <div className="flex flex-col gap-3 border-b border-[var(--hg-line)] pb-4 sm:flex-row sm:items-start sm:justify-between">
          <div>
            <p className="hg-eyebrow">Contexte du poste</p>
            <h2 id="access-context-title" className="mt-1 text-base font-semibold text-[var(--hg-ink)]">Zone et porte d&apos;accès</h2>
            <p className="mt-1 text-sm leading-6 text-[var(--hg-muted)]">Le serveur vérifie l&apos;événement, la porte et le droit avant toute admission.</p>
          </div>
          <button type="button" onClick={() => void loadZones()} disabled={isLoadingZones} className="inline-flex min-h-10 items-center justify-center gap-2 rounded-xl border border-[var(--hg-line)] px-3 text-xs font-semibold text-[var(--hg-muted)] hover:border-[var(--hg-brand)] hover:text-[var(--hg-ink)] disabled:opacity-60">
            <RefreshCw className={isLoadingZones ? 'h-3.5 w-3.5 animate-spin' : 'h-3.5 w-3.5'} aria-hidden="true" /> Actualiser
          </button>
        </div>

        {zonesError ? <div className="mt-4"><StateError error={zonesError} title="Zones indisponibles" onRetry={() => void loadZones()} /></div> : (
          <div className="mt-4 grid gap-4 sm:grid-cols-3">
            <label className="text-xs font-semibold text-[var(--hg-ink)]" htmlFor="access-session">
              Session opérationnelle
              <div className="relative mt-1.5">
                <select id="access-session" value={sessionId} onChange={(event) => { setSessionId(event.target.value); resetScan(); }} disabled={isLoadingZones || activeSessions.length === 0} className="min-h-11 w-full appearance-none rounded-xl border border-[var(--hg-line)] bg-white px-3 pr-9 text-sm font-normal text-[var(--hg-ink)] outline-none focus:border-[var(--hg-brand)] focus:ring-4 focus:ring-[var(--hg-brand)]/10">
                  <option value="">Aucune session disponible</option>
                  {activeSessions.map((session) => <option key={session.id} value={session.id}>{session.name}</option>)}
                </select>
                <ChevronDown className="pointer-events-none absolute right-3 top-3 h-4 w-4 text-[var(--hg-muted)]" aria-hidden="true" />
              </div>
            </label>
            <label className="text-xs font-semibold text-[var(--hg-ink)]" htmlFor="access-zone">
              Zone active
              <div className="relative mt-1.5">
                <select id="access-zone" value={zoneId} onChange={(event) => onZoneChange(event.target.value)} disabled={isLoadingZones || zones.length === 0} className="min-h-11 w-full appearance-none rounded-xl border border-[var(--hg-line)] bg-white px-3 pr-9 text-sm font-normal text-[var(--hg-ink)] outline-none focus:border-[var(--hg-brand)] focus:ring-4 focus:ring-[var(--hg-brand)]/10">
                  <option value="">Aucune zone disponible</option>
                  {zones.map((zone) => <option key={zone.id} value={zone.id}>{zone.name}</option>)}
                </select>
                <ChevronDown className="pointer-events-none absolute right-3 top-3 h-4 w-4 text-[var(--hg-muted)]" aria-hidden="true" />
              </div>
            </label>
            <label className="text-xs font-semibold text-[var(--hg-ink)]" htmlFor="access-gate">
              Porte / point de contrôle
              <div className="relative mt-1.5">
                <select id="access-gate" value={gateId} onChange={(event) => { setGateId(event.target.value); resetScan(); }} disabled={!selectedZone || activeGates.length === 0} className="min-h-11 w-full appearance-none rounded-xl border border-[var(--hg-line)] bg-white px-3 pr-9 text-sm font-normal text-[var(--hg-ink)] outline-none focus:border-[var(--hg-brand)] focus:ring-4 focus:ring-[var(--hg-brand)]/10">
                  <option value="">Aucune porte sélectionnée</option>
                  {activeGates.map((gate: AccessGate) => <option key={gate.id} value={gate.id}>{gate.name}</option>)}
                </select>
                <ChevronDown className="pointer-events-none absolute right-3 top-3 h-4 w-4 text-[var(--hg-muted)]" aria-hidden="true" />
              </div>
            </label>
          </div>
        )}
        {zones.length === 0 && !zonesError && !isLoadingZones && <p className="mt-4 text-sm text-amber-800">Aucune zone active n&apos;est configurée pour cet événement. Configurez d&apos;abord le poste depuis le portail organisateur.</p>}
      </section>

      {result && <section role="status" className="rounded-2xl border border-emerald-200 bg-emerald-50 p-5 text-emerald-950"><div className="flex items-center gap-3"><CheckCircle2 className="h-6 w-6 text-emerald-600" aria-hidden="true" /><div><h2 className="font-semibold">Admission enregistrée</h2><p className="mt-1 text-sm">{result.displayName || 'Invitation'} · {result.admittedCount ?? 0} admis · {result.remainingCount ?? 0} restant(s)</p></div></div><button type="button" onClick={resetScan} className="mt-4 inline-flex min-h-10 items-center gap-2 rounded-xl bg-emerald-700 px-4 text-xs font-semibold text-white hover:bg-emerald-800">Scanner l&apos;invitation suivante</button></section>}

      {Boolean(error) && <StateError error={error} title="Contrôle impossible" onRetry={() => decision ? void resolve(qrInput) : resetScan()} />}

      {Boolean(error) && !decision && !showRefusal && qrInput && (
        <button type="button" onClick={() => setShowRefusal(true)} className="inline-flex min-h-10 rounded-xl border border-rose-300 bg-rose-50 px-4 text-xs font-semibold text-rose-800 hover:bg-rose-100">
          Consigner un refus officiel
        </button>
      )}

      {showRefusal && (
        <AccessRefusalPanel
          invitation={null}
          unknownQr={qrInput || null}
          onSuccess={resetScan}
          onCancel={() => setShowRefusal(false)}
        />
      )}

      {!result && !decision && (
        <section className="rounded-2xl border border-[var(--hg-line)] bg-white p-4 shadow-[var(--hg-shadow-soft)] sm:p-6" aria-labelledby="qr-control-title">
          <div className="flex items-start gap-3"><div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-[var(--hg-brand)] text-white"><QrCode className="h-5 w-5" aria-hidden="true" /></div><div><p className="hg-eyebrow">Décision serveur</p><h2 id="qr-control-title" className="mt-1 text-base font-semibold text-[var(--hg-ink)]">Scanner une invitation</h2><p className="mt-1 text-sm leading-6 text-[var(--hg-muted)]">Présentez le QR ou saisissez-le manuellement. Le contenu reste dans le corps POST et n&apos;est jamais placé dans l&apos;URL.</p></div></div>
          <div className="mt-5"><QrCameraScanner disabled={isResolving || isLoadingZones || !gateId || !sessionId} onDetected={(value) => { setQrInput(value); void resolve(value); }} /></div>
          <div className="my-5 flex items-center gap-3 text-[11px] font-semibold uppercase tracking-[0.14em] text-[var(--hg-muted)]"><span className="h-px flex-1 bg-[var(--hg-line)]" /><span>Ou saisir manuellement</span><span className="h-px flex-1 bg-[var(--hg-line)]" /></div>
          <form className="space-y-3" onSubmit={(event) => { event.preventDefault(); void resolve(qrInput); }}>
            <label className="block text-xs font-semibold text-[var(--hg-ink)]" htmlFor="access-qr-input">Contenu du QR</label>
            <input id="access-qr-input" value={qrInput} onChange={(event) => setQrInput(event.target.value)} disabled={isResolving || !gateId || !sessionId} autoComplete="off" className="min-h-11 w-full rounded-xl border border-[var(--hg-line)] bg-white px-3 font-mono text-xs text-[var(--hg-ink)] outline-none focus:border-[var(--hg-brand)] focus:ring-4 focus:ring-[var(--hg-brand)]/10" placeholder="Coller ou saisir le contenu du QR" />
            <button type="submit" disabled={!gateId || !sessionId || !qrInput || isResolving} className="inline-flex min-h-11 w-full items-center justify-center gap-2 rounded-xl bg-[var(--hg-brand)] px-4 text-xs font-semibold text-white hover:bg-[var(--hg-brand-strong)] disabled:opacity-60 sm:w-auto">{isResolving ? <Loader2 className="h-4 w-4 animate-spin" aria-hidden="true" /> : <ShieldAlert className="h-4 w-4" aria-hidden="true" />} {isResolving ? 'Vérification…' : 'Vérifier l’accès'}</button>
          </form>
        </section>
      )}

      {decision && !showRefusal && <section className={`rounded-2xl border p-5 ${decision.decision === 'ADMIT' ? 'border-emerald-200 bg-emerald-50' : 'border-amber-200 bg-amber-50'}`} aria-live="polite">
        <div className="flex items-start gap-3"><div className={`flex h-10 w-10 shrink-0 items-center justify-center rounded-full ${decision.decision === 'ADMIT' ? 'bg-emerald-600 text-white' : 'bg-amber-200 text-amber-900'}`}>{decision.decision === 'ADMIT' ? <CheckCircle2 className="h-5 w-5" aria-hidden="true" /> : <ShieldAlert className="h-5 w-5" aria-hidden="true" />}</div><div><p className="text-xs font-semibold uppercase tracking-[0.14em]">Décision serveur : {decision.decision}</p><h2 className="mt-1 text-xl font-semibold">{decision.displayName || 'Invitation contrôlée'}</h2><p className="mt-2 text-sm">{decision.reason || 'Aucune précision supplémentaire fournie.'}</p></div></div>
        {decision.decision === 'ADMIT' && <div className="mt-5 flex flex-col gap-4 border-t border-emerald-200 pt-4 sm:flex-row sm:items-end sm:justify-between"><label className="text-xs font-semibold" htmlFor="access-persons">Personnes à admettre<select id="access-persons" value={persons} onChange={(event) => setPersons(Number(event.target.value))} className="mt-1.5 block min-h-11 w-full rounded-xl border border-emerald-200 bg-white px-3 text-sm font-normal sm:w-36"><option value={1}>1 personne</option>{Array.from({ length: Math.max(0, decision.remainingCount || 0) }, (_, index) => index + 1).filter((count) => count > 1).map((count) => <option key={count} value={count}>{count} personnes</option>)}</select></label><button type="button" onClick={() => void submitCheckIn()} disabled={isCheckingIn} className="inline-flex min-h-11 items-center justify-center gap-2 rounded-xl bg-emerald-700 px-5 text-xs font-semibold text-white hover:bg-emerald-800 disabled:opacity-60">{isCheckingIn ? <Loader2 className="h-4 w-4 animate-spin" aria-hidden="true" /> : <UserCheck className="h-4 w-4" aria-hidden="true" />} {isCheckingIn ? 'Enregistrement…' : 'Confirmer l’admission'}</button></div>}
        {decision.decision !== 'ADMIT' && <><p className="mt-4 text-sm font-semibold text-amber-900">Aucune admission n&apos;est possible depuis cette décision. Vérifiez avec le superviseur si nécessaire.</p><button type="button" onClick={() => setShowRefusal(true)} className="mt-4 inline-flex min-h-10 items-center rounded-xl bg-amber-800 px-4 text-xs font-semibold text-white hover:bg-amber-900">Consigner un refus officiel</button></>}
        <button type="button" onClick={resetScan} className="mt-5 inline-flex min-h-10 items-center gap-2 rounded-xl border border-current px-4 text-xs font-semibold">Nouveau scan</button>
      </section>}
    </div>
  );
}
