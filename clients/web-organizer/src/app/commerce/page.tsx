"use client";

import { useEffect, useState } from "react";
import { apiFetch } from "@/lib/api";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";

type Quote = { id: string; currency: string; totalMinor: number; quantity: number };
type Order = { id: string; quoteId: string; status: string };

export default function CommercePage() {
  const [org, setOrg] = useState("");
  const [orgs, setOrgs] = useState<{ id: string; name: string }[]>([]);
  const [sku, setSku] = useState("HG-INV-SELF");
  const [country, setCountry] = useState("CD");
  const [currency, setCurrency] = useState("USD");
  const [quantity, setQuantity] = useState("1");
  const [quote, setQuote] = useState<Quote | null>(null);
  const [orders, setOrders] = useState<Order[]>([]);
  const [message, setMessage] = useState("");
  const [pending, setPending] = useState(false);
  useEffect(() => { apiFetch<{ id: string; name: string }[]>("/api/v1/me/organizations").then(setOrgs).catch(e => setMessage(e.message)); }, []);
  async function run(action: () => Promise<void>) {
    setPending(true); setMessage("");
    try { await action(); } catch (e) { setMessage(e instanceof Error ? e.message : "Service indisponible."); }
    finally { setPending(false); }
  }
  const path = "/api/v1/organizations/" + encodeURIComponent(org);
  return <main className="mx-auto max-w-2xl space-y-5 px-5 py-12">
    <h1 className="text-3xl font-semibold">Devis et commandes</h1>
    <label>Organisation<select className="block w-full border p-3" value={org} onChange={e => { setOrg(e.target.value); setQuote(null); setOrders([]); }}><option value="">Choisir</option>{orgs.map(o => <option key={o.id} value={o.id}>{o.name}</option>)}</select></label>
    <label>Offre<select className="block w-full border p-3" value={sku} onChange={e => setSku(e.target.value)}><option value="HG-INV-SELF">Invitation numérique autonome</option><option disabled value="HG-INV-ASSIST">Accompagnement — réservation requise</option><option disabled value="HG-INV-PRINT">Impression — réservation requise</option></select></label>
    <label>Pays<Input value={country} onChange={e => setCountry(e.target.value)} /></label>
    <label>Devise<Input value={currency} onChange={e => setCurrency(e.target.value)} /></label>
    <label>Quantité<Input type="number" min={1} value={quantity} onChange={e => setQuantity(e.target.value)} /></label>
    <Button disabled={pending || !org} onClick={() => void run(async () => {
      setQuote(await apiFetch<Quote>(path + "/quotes", { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify({ sku, country, currency, quantity: Number(quantity) }) }));
    })}>Calculer le devis</Button>
    {quote && <section><p>Devis {quote.quantity} unités · {quote.totalMinor / 100} {quote.currency}</p>
      <Button disabled={pending} onClick={() => void run(async () => {
        const order = await apiFetch<Order>(path + "/orders", { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify({ quoteId: quote.id, requestKey: quote.id }) });
        setOrders([order, ...orders.filter(o => o.id !== order.id)]); setMessage("Commande créée, paiement en attente."); setQuote(null);
      })}>Créer la commande</Button></section>}
    <Button disabled={pending || !org} onClick={() => void run(async () => setOrders(await apiFetch<Order[]>(path + "/orders")))}>Mes commandes</Button>
    {orders.map(o => <div key={o.id}>{o.id} · {o.status} <Button variant="secondary" disabled={pending || o.status !== "PENDING"} onClick={() => void run(async () => {
      await apiFetch(path + "/payments", { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify({ orderId: o.id }) });
      setMessage("Paiement initialisé.");
    })}>Payer</Button></div>)}
    {message && <p role="status">{message}</p>}
  </main>;
}
