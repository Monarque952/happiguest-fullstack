"use client";

import { useCallback, useEffect, useMemo, useState } from "react";
import Image from "next/image";
import { guestFetch, type PublicInvitationView, type PublicRsvpResponse } from "@/lib/api";

type Attendance = "ACCEPTED" | "DECLINED";
type Step = "choice" | "guests" | "review" | "success";

function dateLabel(value?: string | null) {
  if (!value) return null;
  return new Intl.DateTimeFormat("fr-FR", { dateStyle: "full", timeStyle: "short" }).format(new Date(value));
}

function requestId() { return globalThis.crypto?.randomUUID?.() ?? `${Date.now()}-${Math.random().toString(36).slice(2)}`; }

function GuestBrand() {
  return <div className="brand" data-testid="guest-brand">
    <Image data-testid="guest-brand-mark" className="brand-mark" src="/happiguest-mark.svg" alt="HappiGuest" width={40} height={40} />
    <div><span>HappiGuest</span><small>Votre invitation</small></div>
  </div>;
}

export function GuestRsvpFlow({ token }: { token: string }) {
  const [invitation, setInvitation] = useState<PublicInvitationView>();
  const [attendance, setAttendance] = useState<Attendance>();
  const [selectedGuests, setSelectedGuests] = useState<string[]>([]);
  const [preferences, setPreferences] = useState<Record<string, string>>({});
  const [step, setStep] = useState<Step>("choice");
  const [loading, setLoading] = useState(true);
  const [pending, setPending] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [submitKey, setSubmitKey] = useState<string | null>(null);

  const resolve = useCallback(async () => {
    setLoading(true); setError(null);
    try {
      const next = await guestFetch<PublicInvitationView>("/api/v1/public/invitation-links/resolve", { method: "POST", body: JSON.stringify({ token }) });
      setInvitation(next); setAttendance(next.status === "PENDING" ? undefined : next.status); setSelectedGuests(next.confirmedGuestIds); setPreferences(next.preferences); setStep("choice");
      if (typeof window !== "undefined") window.history.replaceState(null, "", "/i");
    } catch (caught) { setError(caught instanceof Error ? caught.message : "Ce lien invité est indisponible."); } finally { setLoading(false); }
  }, [token]);

  useEffect(() => {
    void Promise.resolve().then(resolve);
    if ("serviceWorker" in navigator) void navigator.serviceWorker.register("/sw.js", { scope: "/" });
  }, [resolve]);

  const selectedNames = useMemo(() => invitation?.guests.filter((guest) => selectedGuests.includes(guest.id)).map((guest) => guest.name) ?? [], [invitation, selectedGuests]);

  async function submit() {
    if (!invitation || !attendance) return;
    setPending(true); setError(null);
    try {
      const key = submitKey ?? requestId();
      setSubmitKey(key);
      await guestFetch<PublicRsvpResponse>(`/api/v1/public/invitations/${invitation.accessId}/rsvp`, { method: "PUT", headers: { "Idempotency-Key": key }, body: JSON.stringify({ status: attendance, confirmedGuestIds: attendance === "ACCEPTED" ? selectedGuests : [], preferences }) }, token);
      setStep("success");
    } catch (caught) { setError(caught instanceof Error ? caught.message : "Votre réponse n’a pas pu être enregistrée."); } finally { setPending(false); }
  }

  if (loading) return <main data-testid="guest-rsvp-shell" className="shell hg-page min-h-[100dvh]"><a className="hg-skip-link" href="#guest-content">Aller au contenu principal</a><GuestBrand /><div id="guest-content" className="card center"><div className="spinner" aria-hidden="true" /><p>Ouverture de votre invitation…</p></div></main>;
  if (error && !invitation) return <main data-testid="guest-rsvp-shell" className="shell hg-page min-h-[100dvh]"><a className="hg-skip-link" href="#guest-content">Aller au contenu principal</a><GuestBrand /><div id="guest-content" className="card center"><span className="eyebrow">Invitation HappiGuest</span><h1>Invitation indisponible</h1><p>{error}</p><button className="button secondary hg-focus-ring" onClick={() => void resolve()}>Réessayer</button></div></main>;
  if (!invitation) return null;

  return <main data-testid="guest-rsvp-shell" className="shell hg-page min-h-[100dvh]"><a className="hg-skip-link" href="#guest-content">Aller au contenu principal</a><GuestBrand /><section id="guest-content" className="card" aria-labelledby="guest-invitation-title">
    <span className="eyebrow">Votre invitation</span><h1 id="guest-invitation-title">{invitation.event.title || invitation.event.name}</h1><p className="lead">Bonjour {invitation.displayName}, nous serions heureux de vous compter parmi nous.</p>
    <div className="event-facts">{dateLabel(invitation.event.startsAt) && <div><span className="fact-label">Quand</span><strong>{dateLabel(invitation.event.startsAt)}</strong></div>}{invitation.event.venue && <div><span className="fact-label">Où</span><strong>{invitation.event.venue}</strong></div>}{invitation.event.rsvpDeadline && <div><span className="fact-label">Réponse souhaitée avant</span><strong>{dateLabel(invitation.event.rsvpDeadline)}</strong></div>}</div>
    {invitation.event.description && <p className="description">{invitation.event.description}</p>}
    {error && <div className="alert" role="alert">{error}</div>}
    {step === "choice" && <div className="flow"><h2>Serez-vous présent(e) ?</h2><p className="muted">Votre réponse peut être modifiée avant la date limite.</p><div className="choice-grid"><button className={`choice ${attendance === "ACCEPTED" ? "selected" : ""}`} onClick={() => { setAttendance("ACCEPTED"); setStep("guests"); }}><span>✓</span><strong>Je serai présent(e)</strong><small>Confirmer les personnes présentes</small></button><button className={`choice ${attendance === "DECLINED" ? "selected" : ""}`} onClick={() => { setAttendance("DECLINED"); setStep("review"); }}><span>×</span><strong>Je ne pourrai pas venir</strong><small>Nous vous remercions de nous prévenir</small></button></div></div>}
    {step === "guests" && <div className="flow"><h2>Qui sera présent ?</h2><p className="muted">Sélectionnez uniquement les personnes inscrites sur cette invitation.</p><div className="guest-list">{invitation.guests.map((guest) => <label key={guest.id} className="guest-row"><input type="checkbox" checked={selectedGuests.includes(guest.id)} onChange={(event) => setSelectedGuests((current) => event.target.checked ? [...current, guest.id] : current.filter((id) => id !== guest.id))} aria-label={guest.name} /><span>{guest.name}</span></label>)}</div><div className="actions"><button className="button secondary" onClick={() => setStep("choice")}>Retour</button><button className="button" disabled={selectedGuests.length === 0} onClick={() => setStep("review")}>Vérifier ma réponse</button></div></div>}
    {step === "review" && <div className="flow"><h2>Vérifiez votre réponse</h2><div className="review"><span className="fact-label">Réponse</span><strong>{attendance === "ACCEPTED" ? "Présent(e)" : "Absent(e)"}</strong>{attendance === "ACCEPTED" && <><span className="fact-label">Personnes confirmées</span><strong>{selectedNames.join(", ")}</strong></>}{invitation.event.dietaryPreferencesEnabled && attendance === "ACCEPTED" && <label className="field"><span>Préférences alimentaires</span><input value={preferences.dietary ?? ""} onChange={(event) => setPreferences({ ...preferences, dietary: event.target.value })} placeholder="Facultatif" /></label>}{invitation.event.accessibilityPreferencesEnabled && attendance === "ACCEPTED" && <label className="field"><span>Besoins d’accessibilité</span><input value={preferences.accessibility ?? ""} onChange={(event) => setPreferences({ ...preferences, accessibility: event.target.value })} placeholder="Facultatif" /></label>}</div><div className="actions"><button className="button secondary" onClick={() => setStep(attendance === "ACCEPTED" ? "guests" : "choice")}>Modifier</button><button className="button" disabled={pending} onClick={() => void submit()}>{pending ? "Enregistrement…" : "Confirmer ma réponse"}</button></div></div>}
    {step === "success" && <div className="success"><div className="success-icon">✓</div><h2>Votre réponse est enregistrée</h2><p>Merci. Vous pouvez encore la modifier tant que la date limite RSVP n’est pas dépassée.</p><button className="button secondary" onClick={() => { setSubmitKey(null); setStep("choice"); }}>Modifier ma réponse</button></div>}
  </section><p className="footer-note">Un problème avec votre invitation ? Contactez l’organisateur de l’événement.</p></main>;
}
