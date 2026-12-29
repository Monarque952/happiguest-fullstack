"use client";

import { useCallback, useEffect, useMemo, useState } from "react";
import { Alert } from "@/components/ui/alert";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { OrganizerAccountShell } from "@/components/organizer-shell";
import { apiFetch, type CommerceOffer, type CommerceQuote, type FairScaleBillingSummary, type FairScaleOrderCheckoutResponse } from "@/lib/api";

type Organization = { id: string; name: string };
const DEFAULT_COUNTRY = "CD";
const DEFAULT_CURRENCY = "USD";

function formatMoney(amountMinor: number | string, currency: string) {
  const amount = Number(amountMinor);
  if (!Number.isFinite(amount)) return "Montant indisponible";
  try {
    return new Intl.NumberFormat("fr-FR", { style: "currency", currency, currencyDisplay: "code" }).format(amount / 100);
  } catch {
    return `${(amount / 100).toFixed(2)} ${currency}`;
  }
}

function statusLabel(status: string) {
  const labels: Record<string, string> = { PENDING: "En attente de paiement", PROCESSING: "Paiement en cours", SUCCEEDED: "Paiement confirmé", PAID: "Paiement confirmé", FAILED: "Paiement refusé", EXPIRED: "Paiement expiré", REVERSED: "Paiement annulé", REFUNDED: "Remboursé" };
  return labels[status.toUpperCase()] ?? status;
}

function statusTone(status: string): "neutral" | "danger" | "success" {
  const value = status.toUpperCase();
  if (["SUCCEEDED", "PAID"].includes(value)) return "success";
  if (["FAILED", "EXPIRED", "REVERSED", "REFUNDED"].includes(value)) return "danger";
  return "neutral";
}

export default function CommercePage() {
  const [organizations, setOrganizations] = useState<Organization[]>([]);
  const [organizationId, setOrganizationId] = useState("");
  const [country, setCountry] = useState(DEFAULT_COUNTRY);
  const [currency, setCurrency] = useState(DEFAULT_CURRENCY);
  const [offers, setOffers] = useState<CommerceOffer[]>([]);
  const [sku, setSku] = useState("");
  const [quantity, setQuantity] = useState("1");
  const [phone, setPhone] = useState("");
  const [quote, setQuote] = useState<CommerceQuote | null>(null);
  const [billings, setBillings] = useState<FairScaleBillingSummary[]>([]);
  const [pending, setPending] = useState(false);
  const [loading, setLoading] = useState(true);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  const selectedOffer = useMemo(() => offers.find((offer) => offer.sku === sku) ?? null, [offers, sku]);
  const numericQuantity = Number(quantity);
  const canQuote = Boolean(organizationId && selectedOffer && Number.isInteger(numericQuantity) && numericQuantity >= selectedOffer.minQty && numericQuantity <= selectedOffer.maxQty);

  const loadOrganizations = useCallback(async () => {
    setLoading(true); setError("");
    try {
      const result = await apiFetch<Organization[]>("/api/v1/me/organizations");
      setOrganizations(result);
      if (!organizationId && result[0]) setOrganizationId(result[0].id);
    } catch (reason) { setError(reason instanceof Error ? reason.message : "Impossible de charger les organisations."); }
    finally { setLoading(false); }
  }, [organizationId]);

  const loadOffers = useCallback(async () => {
    setError("");
    try {
      const result = await apiFetch<CommerceOffer[]>(`/api/v1/commerce/catalog?country=${encodeURIComponent(country)}&currency=${encodeURIComponent(currency)}`);
      setOffers(result);
      setSku((current) => result.some((offer) => offer.sku === current) ? current : result.find((offer) => !offer.reservationRequired)?.sku ?? result[0]?.sku ?? "");
    } catch (reason) { setOffers([]); setSku(""); setError(reason instanceof Error ? reason.message : "Impossible de charger le catalogue."); }
  }, [country, currency]);

  const loadBillings = useCallback(async (id = organizationId) => {
    if (!id) return;
    try { setBillings(await apiFetch<FairScaleBillingSummary[]>(`/api/v1/organizations/${encodeURIComponent(id)}/billing`)); }
    catch (reason) { setError(reason instanceof Error ? reason.message : "Impossible de charger les commandes."); }
  }, [organizationId]);

  useEffect(() => {
    const timer = window.setTimeout(() => { void loadOrganizations(); }, 0);
    return () => window.clearTimeout(timer);
  }, [loadOrganizations]);
  useEffect(() => {
    const timer = window.setTimeout(() => { void loadOffers(); }, 0);
    return () => window.clearTimeout(timer);
  }, [loadOffers]);
  useEffect(() => {
    const timer = window.setTimeout(() => { setQuote(null); void loadBillings(); }, 0);
    return () => window.clearTimeout(timer);
  }, [loadBillings]);

  async function createQuote() {
    if (!canQuote || !selectedOffer) return;
    setPending(true); setError(""); setMessage("");
    try {
      const result = await apiFetch<CommerceQuote>(`/api/v1/organizations/${encodeURIComponent(organizationId)}/quotes`, { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify({ sku: selectedOffer.sku, country, currency, quantity: numericQuantity }) });
      setQuote(result); setMessage("Devis créé. Son montant et ses conditions sont valables pendant 15 minutes.");
    } catch (reason) { setError(reason instanceof Error ? reason.message : "Impossible de créer le devis."); }
    finally { setPending(false); }
  }

  async function checkout() {
    if (!quote || !phone.trim()) return;
    setPending(true); setError(""); setMessage("");
    try {
      const result = await apiFetch<FairScaleOrderCheckoutResponse>(`/api/v1/organizations/${encodeURIComponent(organizationId)}/billing/checkout-quote`, { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify({ quoteId: quote.id, country, phone: phone.trim() }) });
      setMessage(`Paiement initialisé : ${statusLabel(result.status)}. La confirmation dépend du serveur et du webhook FairScale.`);
      setQuote(null); await loadBillings();
    } catch (reason) { setError(reason instanceof Error ? reason.message : "Impossible d’initialiser le paiement."); }
    finally { setPending(false); }
  }

  return <OrganizerAccountShell>
    <div className="w-full">
      <div className="mb-8 flex flex-wrap items-end justify-between gap-4"><div><p className="text-xs font-bold uppercase tracking-[0.2em] text-[var(--accent)]">Commerce FairScale</p><h1 className="mt-3 text-3xl font-semibold tracking-tight">Offres et commandes</h1><p className="mt-2 max-w-2xl text-sm leading-6 text-[var(--muted)]">Préparez un devis, puis lancez le paiement via FairScale. HappiGuest ne contacte jamais directement le prestataire de paiement et n’affiche pas de confirmation avant le retour serveur.</p></div><Button variant="secondary" size="sm" onClick={() => void loadBillings()} disabled={!organizationId || pending}>Actualiser les états</Button></div>
      {error && <Alert tone="danger" className="mb-6">{error}</Alert>}{message && <Alert tone="success" className="mb-6">{message}</Alert>}
      {loading ? <p className="text-sm text-[var(--muted)]">Chargement du commerce…</p> : <div className="grid gap-10 xl:grid-cols-[minmax(0,1fr)_minmax(20rem,0.75fr)]">
        <section className="space-y-5 border-y border-[var(--line)] py-6" aria-labelledby="quote-title"><div><p className="text-xs font-bold uppercase tracking-[0.16em] text-[var(--muted)]">Étape 1</p><h2 id="quote-title" className="mt-2 text-xl font-semibold">Préparer un devis</h2><p className="mt-1 text-sm text-[var(--muted)]">Le montant affiché est un snapshot calculé par l’API HappiGuest.</p></div>
          <label className="block text-sm font-semibold">Organisation<select className="mt-2 h-11 w-full rounded-xl border border-[var(--line)] bg-white px-3 text-sm font-normal" value={organizationId} onChange={(event) => setOrganizationId(event.target.value)}><option value="">Choisir une organisation</option>{organizations.map((item) => <option key={item.id} value={item.id}>{item.name}</option>)}</select></label>
          <div className="grid gap-4 sm:grid-cols-2"><label className="block text-sm font-semibold">Pays<Input className="mt-2" value={country} onChange={(event) => setCountry(event.target.value.toUpperCase())} maxLength={3} /></label><label className="block text-sm font-semibold">Devise<Input className="mt-2" value={currency} onChange={(event) => setCurrency(event.target.value.toUpperCase())} maxLength={3} /></label></div>
          <label className="block text-sm font-semibold">Offre<select className="mt-2 h-11 w-full rounded-xl border border-[var(--line)] bg-white px-3 text-sm font-normal" value={sku} onChange={(event) => setSku(event.target.value)}><option value="">Choisir une offre</option>{offers.map((offer) => <option key={offer.sku} value={offer.sku} disabled={offer.reservationRequired}>{offer.sku}{offer.reservationRequired ? " — réservation requise" : ""}</option>)}</select></label>
          {selectedOffer && <p className="text-sm text-[var(--muted)]">Prix de référence : {formatMoney(selectedOffer.unitMinor, selectedOffer.currency)} · de {selectedOffer.minQty} à {selectedOffer.maxQty} unité(s)</p>}
          <label className="block text-sm font-semibold">Quantité<Input className="mt-2" type="number" min={selectedOffer?.minQty ?? 1} max={selectedOffer?.maxQty} value={quantity} onChange={(event) => setQuantity(event.target.value)} /></label><Button type="button" disabled={!canQuote || pending} onClick={() => void createQuote()}>{pending ? "Calcul…" : "Calculer le devis"}</Button>
          {quote && <div className="space-y-4 rounded-2xl border border-[var(--brand)]/30 bg-[var(--hg-brand-soft)]/40 p-5"><div><p className="text-xs font-bold uppercase tracking-[0.16em] text-[var(--brand)]">Devis snapshot</p><p className="mt-2 text-lg font-semibold">{formatMoney(quote.totalMinor, quote.currency)}</p><p className="mt-1 text-sm text-[var(--muted)]">{quote.quantity} unité(s) · remise {formatMoney(quote.discountMinor, quote.currency)} · taxes {formatMoney(quote.taxMinor, quote.currency)}</p><p className="mt-2 text-xs text-[var(--muted)]">Expire le {new Date(quote.expiresAt).toLocaleString("fr-FR")}</p></div><label className="block text-sm font-semibold">Téléphone de paiement<Input className="mt-2" type="tel" value={phone} onChange={(event) => setPhone(event.target.value)} placeholder="+243…" autoComplete="tel" /></label><Button type="button" disabled={!phone.trim() || pending} onClick={() => void checkout()}>{pending ? "Initialisation…" : "Continuer avec FairScale"}</Button><p className="text-xs leading-5 text-[var(--muted)]">Le retour de cette action signifie seulement que la tentative a été créée. Seul le webhook serveur peut confirmer le paiement.</p></div>}
        </section>
        <section className="border-y border-[var(--line)] py-6" aria-labelledby="billing-title"><div className="flex items-start justify-between gap-3"><div><p className="text-xs font-bold uppercase tracking-[0.16em] text-[var(--muted)]">Étape 2</p><h2 id="billing-title" className="mt-2 text-xl font-semibold">Historique des états</h2></div><span className="text-xs text-[var(--muted)]">{billings.length} entrée(s)</span></div>{billings.length === 0 ? <p className="mt-6 border-t border-[var(--line)] pt-6 text-sm leading-6 text-[var(--muted)]">Aucune commande FairScale pour cette organisation.</p> : <div className="mt-5 divide-y divide-[var(--line)] border-y border-[var(--line)]">{billings.map((billing) => <article key={billing.billingId} className="space-y-2 py-4"><div className="flex flex-wrap items-start justify-between gap-3"><div><p className="font-semibold">{billing.planCode === "ORDER" ? "Commande ponctuelle" : billing.planCode}</p><p className="mt-1 text-xs text-[var(--muted)]">{new Date(billing.createdAt).toLocaleString("fr-FR")}</p></div><span className="text-sm font-semibold">{formatMoney(billing.amountMinor, billing.currency)}</span></div><Alert tone={statusTone(billing.status)} className="border-l-2 px-3 py-2">{statusLabel(billing.status)}</Alert></article>)}</div>}</section>
      </div>}
    </div>
  </OrganizerAccountShell>;
}
